package com.globalbattle.rules;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.api.BattleMemory;
import com.globalbattle.api.MoveUsageRecord;
import com.globalbattle.api.PokemonMemory;
import com.globalbattle.api.SideMemory;
import com.globalbattle.api.TurnRecord;
import com.globalbattle.battle.BattleIdentityResolver;
import com.globalbattle.config.GlobalRulesConfig;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;

public final class RulesEngine {
   private RulesEngine() {
   }

   public static boolean checkTurnCap(PokemonBattle battle, BattleMemory mem) {
      GlobalRulesConfig c = GlobalRulesConfig.current();
      if (c.enabled && c.turnCap != null && c.turnCap.enabled) {
         int max = Math.max(1, c.turnCap.maxTurns);
         int turn = currentTurnNumber(battle, mem);
         if (turn > max) {
            try {
               battle.broadcastChatMessage(Component.literal("§e[全局战斗] §c回合数已达上限(" + max + "),本场战斗自动结束!"));
               battle.end();
               return true;
            } catch (Exception var6) {
               GlobalBattleCoreMod.LOGGER.warn("[GlobalBattle] 回合上限结束战斗失败", var6);
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static int currentTurnNumber(PokemonBattle battle, BattleMemory mem) {
      try {
         if (mem.currentTurn() != null) {
            return mem.currentTurn().turnNumber;
         }
      } catch (Exception var4) {
      }

      try {
         return Math.max(1, battle.getTurn());
      } catch (Exception var3) {
         return 1;
      }
   }

   public static void onMoveUsed(PokemonBattle battle, BattleMemory mem, MoveUsageRecord r) {
      GlobalRulesConfig c = GlobalRulesConfig.current();
      if (c.enabled) {
         try {
            if (c.isBanned(r.moveId) && r.moveId != null) {
               mem.bannedMoveHits.merge(r.moveId, 1, Integer::sum);
               int count = (Integer)mem.bannedMoveHits.get(r.moveId);
               battle.broadcastChatMessage(Component.literal("§e[全局战斗] §c检测到禁用技能 [" + r.moveName + "] 被使用(第" + count + "次)"));
               GlobalBattleCoreMod.LOGGER.info("[GlobalBattle] 禁用技能命中: {} 使用 {} ({})", new Object[]{r.userPNX, r.moveName, r.moveId});
               return;
            }

            if (c.memoryRules.isEmpty()) {
               return;
            }

            int turn = currentTurnNumber(battle, mem);

            for(GlobalRulesConfig.MemoryRule rule : c.memoryRules) {
               if (rule != null && rule.id != null) {
                  try {
                     if (matches(battle, mem, rule, r, turn)) {
                        mem.matchedRules.add(rule.id + "@turn" + turn);

                        while(mem.matchedRules.size() > 256) {
                           mem.matchedRules.remove(0);
                        }

                        if (rule.then != null && rule.then.message != null && !rule.then.message.isBlank()) {
                           battle.broadcastChatMessage(Component.literal("§e[全局战斗] " + rule.then.message));
                        }

                        if (rule.then != null && rule.then.multiplyDamage != (double)1.0F && r.userPNX != null) {
                           mem.pendingDamageMultipliers.merge(r.userPNX, rule.then.multiplyDamage, (a, b) -> a * b);
                        }

                        GlobalBattleCoreMod.LOGGER.info("[GlobalBattle] 记忆规则命中: {} (回合{}, 使用方{} 技能{})", new Object[]{rule.id, turn, r.userPNX, r.moveName});
                     }
                  } catch (Exception var8) {
                     GlobalBattleCoreMod.LOGGER.debug("[GlobalBattle] 规则 {} 判定异常: {}", rule.id, var8.toString());
                  }
               }
            }
         } catch (Exception var9) {
            GlobalBattleCoreMod.LOGGER.warn("[GlobalBattle] 规则引擎异常", var9);
         }
      }

   }

   private static boolean matches(PokemonBattle battle, BattleMemory mem, GlobalRulesConfig.MemoryRule rule, MoveUsageRecord r, int turn) {
      GlobalRulesConfig.MemoryRule.When w = rule.when;
      if (w == null) {
         return true;
      } else {
         String subj = w.subject == null ? "attacker" : w.subject.toLowerCase(Locale.ROOT);
         if (!subjectMatches(battle, mem, subj, r)) {
            return false;
         } else {
            if (w.opponentLastMoveType != null && !w.opponentLastMoveType.isEmpty()) {
               String oppType = opponentLastMoveType(mem, r, turn);
               if (oppType == null || !listContains(w.opponentLastMoveType, oppType)) {
                  return false;
               }
            }

            if (w.myLastMoveType != null && !w.myLastMoveType.isEmpty()) {
               PokemonMemory self = mem.pokemon(r.userPNX);
               String myType = self == null ? null : self.lastTypeUsedBefore(turn);
               if (myType == null || !listContains(w.myLastMoveType, myType)) {
                  return false;
               }
            }

            return w.turnAtLeast == null || turn >= w.turnAtLeast;
         }
      }
   }

   private static boolean subjectMatches(PokemonBattle battle, BattleMemory mem, String subj, MoveUsageRecord r) {
      try {
         switch (subj) {
            case "attacker":
               return true;
            case "defender":
               return r.targetPNX != null && mem.pokemon(r.targetPNX) != null;
            case "playerside":
            case "player":
               return isSidePlayer(battle, mem, r.userPNX);
            case "wildside":
            case "wild":
               return isWild(battle) && !isSidePlayer(battle, mem, r.userPNX);
            case "npcside":
            case "npc":
               return !isWild(battle) && !isSidePlayer(battle, mem, r.userPNX);
            default:
               return subj.equalsIgnoreCase(r.userPNX);
         }
      } catch (Exception var6) {
         return false;
      }
   }

   private static boolean isSidePlayer(PokemonBattle battle, BattleMemory mem, String pnx) {
      SideMemory s = (SideMemory)mem.sides.get(BattleMemory.sideIdOf(pnx));
      if (s != null && s.hasPlayer) {
         return true;
      } else {
         try {
            return BattleIdentityResolver.isPlayerSide(battle, pnx);
         } catch (Exception var5) {
            return false;
         }
      }
   }

   private static boolean isWild(PokemonBattle battle) {
      try {
         return battle.isPvW();
      } catch (Exception var2) {
         return false;
      }
   }

   private static String opponentLastMoveType(BattleMemory mem, MoveUsageRecord r, int turn) {
      try {
         String mySide = BattleMemory.sideIdOf(r.userPNX);
         if (mySide == null) {
            return null;
         }

         for(int i = mem.turns.size() - 1; i >= 0; --i) {
            TurnRecord tr = (TurnRecord)mem.turns.get(i);
            if (tr.turnNumber < turn) {
               for(MoveUsageRecord m : tr.byPokemon.values()) {
                  if (m.userPNX != null && !BattleMemory.sideIdOf(m.userPNX).equalsIgnoreCase(mySide)) {
                     return m.type;
                  }
               }
            }
         }

         for(SideMemory side : mem.sides.values()) {
            if (side.sideId != null && !side.sideId.equalsIgnoreCase(mySide)) {
               for(PokemonMemory pm : side.pokemon.values()) {
                  String t = pm.lastTypeUsedBefore(turn);
                  if (t != null) {
                     return t;
                  }
               }
            }
         }
      } catch (Exception var9) {
      }

      return null;
   }

   private static boolean listContains(List<String> list, String v) {
      if (list != null && v != null) {
         String vv = v.toLowerCase(Locale.ROOT);

         for(String s : list) {
            if (s != null && s.equalsIgnoreCase(vv)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }
}
