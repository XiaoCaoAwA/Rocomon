package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.ActiveBattlePokemon;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.api.BattleMemory;
import com.globalbattle.api.MarkState;
import com.globalbattle.api.MoveUsageRecord;
import com.globalbattle.api.PokemonMemory;
import com.globalbattle.api.SideMemory;
import com.globalbattle.api.TurnRecord;
import com.globalbattle.rules.RulesEngine;
import com.globalbattle.util.Ids;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ShowdownLogParser {
   private static int seenMarkLines = 0;

   private ShowdownLogParser() {
   }

   public static boolean parseLine(BattleMemory mem, PokemonBattle battle, String entry, long tick) {
      if (entry != null && !entry.isEmpty()) {
         if (entry.indexOf(10) < 0) {
            return parseOne(mem, battle, entry, tick);
         } else {
            boolean used = false;

            for(String line : entry.split("\n")) {
               if (parseOne(mem, battle, line, tick)) {
                  used = true;
               }
            }

            return used;
         }
      } else {
         return false;
      }
   }

   private static boolean parseOne(BattleMemory mem, PokemonBattle battle, String line, long tick) {
      if (line != null && !line.isEmpty()) {
         try {
            String[] p = line.split("\\|", -1);
            if (p.length < 2) {
               return false;
            } else {
               String code = p[1].trim();
               switch (code) {
                  case "move":
                     return handleMove(mem, battle, p, tick);
                  case "switch":
                  case "drag":
                  case "replace": {
                     String pnx = pnxOf(p.length > 2 ? p[2] : null);
                     if (pnx != null) {
                        PokemonMemory pm = ensurePokemon(mem, battle, pnx);
                        if (pm != null) {
                           pm.clearCombatHistory();
                        }

                        event(mem, line);
                     }

                     return false;
                  }
                   case "faint":
                  case "-faint": {
                     String pnx = pnxOf(p.length > 2 ? p[2] : null);
                     if (pnx != null) {
                        PokemonMemory pm = mem.pokemon(pnx);
                        if (pm != null) {
                           ++pm.timesFainted;
                        }
                     }

                     event(mem, line);
                     return false;
                  }
                   case "-crit": {
                     String pnx = pnxOf(p.length > 2 ? p[2] : null);
                     ShowdownLogParser.TouchRecord.lastMove(mem, pnx).ifPresent((r) -> r.crit = true);
                     return false;
                  }
                   case "-miss": {
                     String pnx = pnxOf(p.length > 2 ? p[2] : null);
                     ShowdownLogParser.TouchRecord.lastMove(mem, pnx).ifPresent((r) -> r.hit = false);
                     return false;
                  }
                   case "-sidestart":
                  case "-sideend":
                     String sideId = pnxOf(p.length > 2 ? p[2] : null);
                     String shown = p.length > 3 ? p[3].trim() : "";
                     if (sideId != null && !shown.isEmpty()) {
                        SideMemory sm = mem.ensureSide(sideId);
                        String markId = toId(shown);
                        int reported = p.length > 4 ? parseStacks(p[4]) : 0;
                        if ("-sidestart".equals(code)) {
                           MarkState m = sm.noteMarkStart(markId, shown, safeTurn(battle));
                           if (reported > 0 && m != null) {
                              m.stacks = reported;
                           }
                        } else {
                           sm.noteMarkEnd(markId);
                        }

                        if (seenMarkLines < 20) {
                           ++seenMarkLines;
                           GlobalBattleCoreMod.LOGGER.info("[Rocomon] 解析到 {} side={} 显示名=[{}] → 印记 id={} 层数={} 累计 {} 条", new Object[]{code, sideId, shown, markId, reported, seenMarkLines});
                        }

                        event(mem, line(p));
                     }

                     return false;
                  case "-damage":
                  case "-heal":
                  case "turn":
                  case "start":
                  case "-boost":
                  case "t:":
                  case "win":
                  case "end":
                     return false;
                  default:
                     return false;
               }
            }
         } catch (Exception var15) {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean handleMove(BattleMemory mem, PokemonBattle battle, String[] p, long tick) {
      String userPnx = pnxOf(p.length > 2 ? p[2] : null);
      if (userPnx == null) {
         return false;
      } else {
         String moveToken = p.length > 3 ? p[3] : null;
         String targetToken = p.length > 4 ? p[4] : null;
         TurnRecord turn = ensureTurn(mem, battle);
         MoveUsageRecord r = new MoveUsageRecord();
         r.userPNX = userPnx;
         r.targetPNX = pnxOf(targetToken);
         r.recordedAtTick = tick;
         r.turnNumber = turn.turnNumber;
         MoveInfoResolver.resolve(moveToken, r);
         turn.byPokemon.put(userPnx, r);
         PokemonMemory self = ensurePokemon(mem, battle, userPnx);
         if (self != null) {
            self.recordUsed(r);
            if (r.targetPNX != null) {
               PokemonMemory target = mem.pokemon(r.targetPNX);
               if (target == null) {
                  target = ensurePokemon(mem, battle, r.targetPNX);
               }

               if (target != null) {
                  target.recordReceived(r);
               }
            }
         }

         event(mem, line(p));

         try {
            RulesEngine.onMoveUsed(battle, mem, r);
         } catch (Exception var12) {
         }

         return true;
      }
   }

   private static PokemonMemory ensurePokemon(BattleMemory mem, PokemonBattle battle, String pnx) {
      String sideId = BattleMemory.sideIdOf(pnx);
      PokemonMemory pm = mem.ensureSide(sideId).ensurePokemon(pnx);

      try {
         for(ActiveBattlePokemon abp : battle.getActivePokemon()) {
            if (pnx.equals(abp.getPNX())) {
               BattleIdentityResolver.refresh(pm, abp);
               break;
            }
         }
      } catch (Exception var7) {
      }

      return pm;
   }

   private static TurnRecord ensureTurn(BattleMemory mem, PokemonBattle battle) {
      TurnRecord cur = mem.currentTurn();
      int t = safeTurn(battle);
      if (cur == null) {
         return mem.startTurn(Math.max(1, t));
      } else {
         return t > 0 && cur.turnNumber < t ? mem.startTurn(t) : cur;
      }
   }

   static int safeTurn(PokemonBattle battle) {
      try {
         return battle.getTurn();
      } catch (Exception var2) {
         return 0;
      }
   }

   static String pnxOf(String seg) {
      if (seg == null) {
         return null;
      } else {
         String s = seg.trim();
         if (s.isEmpty()) {
            return null;
         } else {
            int colon = s.indexOf(58);
            String head = colon >= 0 ? s.substring(0, colon).trim() : s;
            if (head.matches("p\\d[a-z]?")) {
               return head;
            } else {
               Matcher m = Pattern.compile("(p\\d[a-z]?)").matcher(s);
               return m.find() ? m.group(1) : null;
            }
         }
      }
   }

   static String toId(String shown) {
      return Ids.toId(shown);
   }

   static int parseStacks(String raw) {
      if (raw == null) {
         return 0;
      } else {
         try {
            return Math.max(0, Integer.parseInt(raw.trim()));
         } catch (NumberFormatException var2) {
            return 0;
         }
      }
   }

   private static void event(BattleMemory mem, String line) {
      TurnRecord cur = mem.currentTurn();
      if (cur != null && cur.events.size() < 256) {
         cur.events.add(line);
      }

   }

   private static String line(String[] p) {
      return String.join("|", p);
   }

   public static String describeActors(PokemonBattle battle) {
      try {
         List<String> ids = new ArrayList();
         battle.getActors().forEach((a) -> ids.add(a.getShowdownId()));
         return String.join(",", ids);
      } catch (Exception var2) {
         return "?";
      }
   }

   private static final class TouchRecord {
      static Optional<MoveUsageRecord> lastMove(BattleMemory mem, String pnx) {
         if (pnx == null) {
            return Optional.empty();
         } else {
            List<TurnRecord> turns = mem.turns;

            for(int i = turns.size() - 1; i >= 0 && i >= turns.size() - 6; --i) {
               MoveUsageRecord r = ((TurnRecord)turns.get(i)).moveOf(pnx);
               if (r != null) {
                  return Optional.of(r);
               }
            }

            return Optional.empty();
         }
      }
   }
}
