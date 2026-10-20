package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.battles.BattleStartedEvent;
import com.cobblemon.mod.common.api.events.battles.BattleVictoryEvent;
import com.cobblemon.mod.common.battles.ActiveBattlePokemon;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.api.BattleMemory;
import com.globalbattle.api.MoveUsageRecord;
import com.globalbattle.api.PokemonMemory;
import com.globalbattle.api.SideMemory;
import com.globalbattle.api.TurnRecord;
import com.globalbattle.config.GlobalRulesConfig;
import com.globalbattle.rules.RulesEngine;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

public final class BattleObserver {
   private static boolean registered;

   private BattleObserver() {
   }

   public static synchronized void register() {
      if (!registered) {
         registered = true;
         CobblemonEvents.BATTLE_STARTED_POST.subscribe(BattleObserver::onBattleStarted);
         CobblemonEvents.BATTLE_VICTORY.subscribe(BattleObserver::onBattleVictory);
         CobblemonEvents.BATTLE_FLED.subscribe((e) -> {
            try {
               PokemonBattle b = e.getBattle();
               if (b != null) {
                  finalizeIfEnded(b);
               }
            } catch (Exception var2) {
            }

         });
         ServerTickEvents.END_SERVER_TICK.register(BattleObserver::onServerTick);
         ServerLifecycleEvents.SERVER_STOPPING.register((ServerLifecycleEvents.ServerStopping)(server) -> {
            int n = BattleMemoryRegistry.liveCount();
            if (n > 0) {
               GlobalBattleCoreMod.LOGGER.info("[GlobalBattle] 服务端停止,清理 {} 场未归档战斗记忆。", n);
            }

            BattleMemoryRegistry.clearAll();
         });
         GlobalBattleCoreMod.LOGGER.info("[GlobalBattle] 战斗观察器已注册(CobblemonEvents + ServerTick)。");
      }
   }

   private static void onBattleStarted(BattleStartedEvent.Post ev) {
      try {
         if (!GlobalRulesConfig.current().enabled) {
            return;
         }

         PokemonBattle battle = ev.getBattle();
         if (battle == null) {
            return;
         }

         BattleMemory mem = BattleMemoryRegistry.register(battle);
         if (mem == null) {
            return;
         }

         mem.battleTypeLabel = guessBattleType(battle);
         int t = ShowdownLogParser.safeTurn(battle);
         if (mem.currentTurn() == null) {
            mem.startTurn(Math.max(1, t));
         }

         refreshAllIdentities(battle, mem);
         GlobalBattleCoreMod.LOGGER.debug("[GlobalBattle] 战斗开始记录: {}", battle.getBattleId());
      } catch (Exception e) {
         GlobalBattleCoreMod.LOGGER.warn("[GlobalBattle] 开战注册失败", e);
      }

   }

   private static void onBattleVictory(BattleVictoryEvent ev) {
      try {
         finalizeIfEnded(ev.getBattle());
      } catch (Exception var2) {
      }

   }

   private static void onServerTick(MinecraftServer server) {
      if (server != null) {
         if (GlobalRulesConfig.current().enabled) {
            List<BattleMemoryRegistry.Entry> entries = BattleMemoryRegistry.allLive();
            if (!entries.isEmpty()) {
               long tick = (long)server.getTickCount();

               for(BattleMemoryRegistry.Entry entry : entries) {
                  try {
                     PokemonBattle battle = entry.battle;
                     BattleMemory mem = entry.memory;
                     if (battle != null && mem != null) {
                        if (battle.getEnded()) {
                           finalizeBattle(battle, mem);
                        } else {
                           int t = ShowdownLogParser.safeTurn(battle);
                           if (t > 0 && (mem.currentTurn() == null || mem.currentTurn().turnNumber < t)) {
                              mem.startTurn(t);
                           }

                           if ("unknown".equals(mem.battleTypeLabel)) {
                              mem.battleTypeLabel = guessBattleType(battle);
                           }

                           List<String> log = battle.getShowdownMessages();
                           if (log != null && !log.isEmpty()) {
                              int size = log.size();
                              int start;
                              if (mem.processedLogLines > 0 && size >= mem.processedLogLines) {
                                 start = mem.processedLogLines;
                              } else {
                                 start = 0;
                                 mem.processedLogLines = 0;
                                 String tail = mem.lastProcessedTail;
                                 if (tail != null) {
                                    int probe = Math.max(0, size - 256);

                                    for(int i = size - 1; i >= probe; --i) {
                                       if (tail.equals(log.get(i))) {
                                          start = i + 1;
                                          break;
                                       }
                                    }
                                 }
                              }

                              int end = Math.min(size, start + 64);

                              for(int i = start; i < end; ++i) {
                                 ShowdownLogParser.parseLine(mem, battle, (String)log.get(i), tick);
                              }

                              if (end > start) {
                                 mem.processedLogLines = Math.max(mem.processedLogLines, end);
                                 mem.lastProcessedTail = (String)log.get(end - 1);
                              }
                           }

                           refreshAllIdentities(battle, mem);
                           MarksSync.pushIfChanged(battle, mem);
                           if (RulesEngine.checkTurnCap(battle, mem)) {
                           }
                        }
                     }
                  } catch (Exception e) {
                     GlobalBattleCoreMod.LOGGER.warn("[GlobalBattle] 轮询战斗异常 {}", entry.memory.battleId, e);
                  }
               }

            }
         }
      }
   }

   private static void refreshAllIdentities(PokemonBattle battle, BattleMemory mem) {
      try {
         for(ActiveBattlePokemon abp : battle.getActivePokemon()) {
            String pnx = abp.getPNX();
            if (pnx != null) {
               SideMemory side = mem.ensureSide(BattleMemory.sideIdOf(pnx));
               PokemonMemory pm = side.ensurePokemon(pnx);
               BattleIdentityResolver.refresh(pm, abp);
               if (pm.sideId == null) {
                  pm.sideId = side.sideId;
               }

               try {
                  if (BattleIdentityResolver.isPlayerSide(battle, pnx)) {
                     side.hasPlayer = true;
                  }
               } catch (Exception var8) {
               }
            }
         }
      } catch (Exception var9) {
      }

   }

   private static void finalizeIfEnded(PokemonBattle battle) {
      if (battle != null && battle.getEnded()) {
         BattleMemoryRegistry.get(battle.getBattleId()).ifPresent((mem) -> finalizeBattle(battle, mem));
      }
   }

   private static String guessBattleType(PokemonBattle battle) {
      try {
         if (battle.isPvW()) {
            return "wild";
         }

         if (battle.isPvP()) {
            return "pvp";
         }

         if (battle.isPvN()) {
            return "npc";
         }
      } catch (Exception var2) {
      }

      return "unknown";
   }

   private static void finalizeBattle(PokemonBattle battle, BattleMemory mem) {
      BattleMemoryRegistry.unregister(battle);
      StringBuilder sb = new StringBuilder();
      sb.append(mem.summarize());
      List<TurnRecordSlim> last = new ArrayList();
      int from = Math.max(0, mem.turns.size() - 2);

      for(int i = from; i < mem.turns.size(); ++i) {
         TurnRecord tr = (TurnRecord)mem.turns.get(i);

         for(MoveUsageRecord m : tr.byPokemon.values()) {
            last.add(new TurnRecordSlim(i + 1, m.summarize()));
         }
      }

      String lv = GlobalRulesConfig.current().logLevel;
      boolean off = "off".equalsIgnoreCase(lv);
      boolean verbose = "verbose".equalsIgnoreCase(lv);
      if (!off) {
         GlobalBattleCoreMod.LOGGER.info("[GlobalBattle] 战斗结束记忆归档(battle={}, 回合数={}): {}", new Object[]{battle.getBattleId(), mem.turns.size(), sb});

         for(TurnRecordSlim s : last) {
            if (verbose) {
               GlobalBattleCoreMod.LOGGER.info("[GlobalBattle]  回合#{} {}", s.turn, s.text);
            } else {
               GlobalBattleCoreMod.LOGGER.debug("[GlobalBattle]  回合#{} {}", s.turn, s.text);
            }
         }
      }

   }

   private static record TurnRecordSlim(int turn, String text) {
   }
}
