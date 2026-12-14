package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.net.BattleStageS2CPayload;
import com.globalbattle.settings.BattleSystemAccess;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import kotlin.Unit;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class StageSync {
   private static final String BOOST = "|-boost|";
   private static final String UNBOOST = "|-unboost|";
   private static final String CLEAR = "|-clearboost|";
   private static final String RESET = "|-resetboosts|";
   private static final String CLEAR_POSITIVE = "|-clearpositiveboost|";
   private static final String CLEAR_NEGATIVE = "|-clearnegativeboost|";
   private static final String SWITCH = "|switch|";
   private static final String DRAG = "|drag|";
   private static final List<String> STAGE_IDS = List.of("atk", "def", "spa", "spd", "spe");
   private static final int MAX_BATTLES = 8;
   private static final int CAP = 99;
   private static final Map<UUID, Map<String, Map<String, Integer>>> BY_BATTLE = Collections.synchronizedMap(new LinkedHashMap<UUID, Map<String, Map<String, Integer>>>(4, 0.75F, false) {
      protected boolean removeEldestEntry(Map.Entry<UUID, Map<String, Map<String, Integer>>> var1) {
         return this.size() > 8;
      }
   });
   private static String lastSig = "";
   private static UUID lastBattle;
   private static final int MAX_LOGGED = 20;
   private static int logged;
   private static int pushes;
   private static final int MAX_PLAYED = 8;
   private static int played;
   private static final int MAX_PLAYED_SWITCH = 4;
   private static int playedSwitch;
   private static int parseFails;
   private static int swapped;
   private static final Map<String, Integer> STEP_SEEN = new HashMap();
   private static final int STEP_BUDGET = 4;
   private static int stepTotal;
   private static volatile int emptied;

   private StageSync() {
   }

   public static void observe(PokemonBattle var0, String var1) {
      if (var0 != null && var1 != null) {
         if (var1.contains("|debug|gbrocostat|")) {
            var0.dispatchGo(() -> { play(var0, var1, System.currentTimeMillis()); return Unit.INSTANCE; });
         } else if (!BattleSystemAccess.enabled(var0)) {
            return;
         } else if (var1.contains("|-boost|") || var1.contains("|-unboost|") || var1.contains("|-clearboost|") || var1.contains("|-resetboosts|") || var1.contains("|switch|") || var1.contains("|drag|")) {
            long var2 = System.currentTimeMillis();
            var0.dispatchGo(() -> {
               play(var0, var1, var2);
               return Unit.INSTANCE;
            });
         }
      }
   }

   private static void play(PokemonBattle var0, String var1, long var2) {
      try {
         int var4 = handle(var0, var1);
         if (var4 > 0) {
            push(var0);
         }

         long var5 = System.currentTimeMillis() - var2;
         if (!var1.contains("|switch|") && !var1.contains("|drag|")) {
            if (played < 8) {
               ++played;
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 段位播放时刻 第{}条 延迟={}ms 改了={} 原行={}", new Object[]{played, var5, var4, brief(var1)});
            }
         } else if (playedSwitch < 4) {
            ++playedSwitch;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 换人播放时刻 第{}条 延迟={}ms 改了={} 原行={}", new Object[]{playedSwitch, var5, var4, brief(var1)});
         }
      } catch (Throwable var7) {
         if (parseFails < 2) {
            ++parseFails;
            GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 段位行解析失败: {}", String.valueOf(var7));
         }
      }

   }

   // Called by the timed Roco instruction itself. Requeuing from here would
   // put the stat change after the remainder of the turn.
   static void applyRoco(PokemonBattle battle, String slot, String stat, int value) {
      synchronized (BY_BATTLE) {
         table(battle).computeIfAbsent("roco:" + slot, key -> new LinkedHashMap<>()).put(stat, clamp(value));
      }
      if (!battle.getPlayers().isEmpty()) push(battle);
   }

   static int rocoStage(PokemonBattle battle, String slot, String stat) {
      synchronized (BY_BATTLE) {
         return table(battle).getOrDefault("roco:" + slot, Map.of()).getOrDefault(stat, 0);
      }
   }

   private static int handle(PokemonBattle var0, String var1) {
      int custom = var1.indexOf("|debug|gbrocostat|");
      if(custom>=0) {
         String[] fields=var1.substring(custom+"|debug|gbrocostat|".length()).split("\\|",-1);
         if(fields.length<3 || !fields[0].matches("p[1-4][a-c]") || !STAGE_IDS.contains(fields[1]))return 0;
         int value=Integer.parseInt(fields[2].trim());
         table(var0).computeIfAbsent("roco:"+fields[0], key->new LinkedHashMap<>()).put(fields[1],Math.max(-99,Math.min(99,value)));
         return 1;
      }
      int var2 = var1.indexOf("|-boost|");
      if (var2 >= 0) {
         return apply(var0, var1.substring(var2 + "|-boost|".length()), 1);
      } else {
         var2 = var1.indexOf("|-unboost|");
         if (var2 >= 0) {
            return apply(var0, var1.substring(var2 + "|-unboost|".length()), -1);
         } else {
            var2 = var1.indexOf("|-resetboosts|");
            if (var2 >= 0) {
               return reset(var0, var1.substring(var2 + "|-resetboosts|".length()));
            } else {
               var2 = var1.indexOf("|-clearboost|");
               if (var2 >= 0) {
                  return clear(var0, var1.substring(var2 + "|-clearboost|".length()), 0);
               } else {
                  var2 = var1.indexOf("|-clearpositiveboost|");
                  if (var2 >= 0) {
                     return clear(var0, var1.substring(var2 + "|-clearpositiveboost|".length()), 1);
                  } else {
                     var2 = var1.indexOf("|-clearnegativeboost|");
                     if (var2 >= 0) {
                        return clear(var0, var1.substring(var2 + "|-clearnegativeboost|".length()), -1);
                     } else {
                        var2 = var1.indexOf("|switch|");
                        if (var2 >= 0) {
                           return swap(var0, var1.substring(var2 + "|switch|".length()));
                        } else {
                           var2 = var1.indexOf("|drag|");
                           return var2 >= 0 ? swap(var0, var1.substring(var2 + "|drag|".length())) : 0;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static int swap(PokemonBattle var0, String var1) {
      String var2 = slotOf(var1.split("\\|", -1)[0]);
      if (var2.isEmpty()) {
         return 0;
      } else {
         Map var3 = (Map)table(var0).get(var2);
         if (var3 == null) {
            return 0;
         } else {
            int var4 = 0;

            for(String var6 : STAGE_IDS) {
               if ((Integer)var3.getOrDefault(var6, 0) != 0) {
                  var3.put(var6, 0);
                  ++var4;
               }
            }

            if (var4 > 0 && swapped < 6) {
               ++swapped;
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 换人清段位 槽位={} 清了={} 项（引擎侧是静默清零，机器行里没有这一条）", var2, var4);
            }

            return var4;
         }
      }
   }

   private static int apply(PokemonBattle var0, String var1, int var2) {
      String[] var3 = var1.split("\\|", -1);
      if (var3.length < 3) {
         return 0;
      } else {
         String var4 = slotOf(var3[0]);
         String var5 = statOf(var3[1]);
         if (!var4.isEmpty() && var5 != null) {
            int var6 = num(var3[2], 1);
            if (var6 == 0) {
               return 0;
            } else {
               Map var7 = (Map)table(var0).computeIfAbsent(var4, (var0x) -> new LinkedHashMap());
               int var8 = clamp((Integer)var7.getOrDefault(var5, 0) + var2 * var6);
               var7.put(var5, var8);
               noteStep(var4, var5, var2 * var6, var8, var1);
               return 1;
            }
         } else {
            return 0;
         }
      }
   }

   private static void noteStep(String var0, String var1, int var2, int var3, String var4) {
      if (stepTotal < 24) {
         String var5 = var0 + "/" + var1;
         int var6 = (Integer)STEP_SEEN.getOrDefault(var5, 0);
         if (var6 < 4) {
            STEP_SEEN.put(var5, var6 + 1);
            ++stepTotal;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 段位累加 槽位={} 项={} 第{}次 本步={} 累计={} 原行={}", new Object[]{var0, var1, var6 + 1, var2, var3, brief(var4)});
         }
      }
   }

   private static String brief(String var0) {
      String var1 = var0 == null ? "" : var0;
      return var1.length() <= 48 ? var1 : var1.substring(0, 48);
   }

   private static int reset(PokemonBattle var0, String var1) {
      String[] var2 = var1.split("\\|", -1);
      if (var2.length < 2) {
         return 0;
      } else {
         String var3 = slotOf(var2[0]);
         String var4 = statOf(var2[1]);
         if (!var3.isEmpty() && var4 != null) {
            ((Map)table(var0).computeIfAbsent(var3, (var0x) -> new LinkedHashMap())).put(var4, 0);
            return 1;
         } else {
            return 0;
         }
      }
   }

   private static int clear(PokemonBattle var0, String var1, int var2) {
      String var3 = slotOf(var1.split("\\|", -1)[0]);
      if (var3.isEmpty()) {
         return 0;
      } else {
         Map var4 = (Map)table(var0).computeIfAbsent(var3, (var0x) -> new LinkedHashMap());

         for(String var6 : STAGE_IDS) {
            int var7 = (Integer)var4.getOrDefault(var6, 0);
            if (var2 == 0 || var2 > 0 && var7 > 0 || var2 < 0 && var7 < 0) {
               var4.put(var6, 0);
            }
         }

         return 1;
      }
   }

   private static Map<String, Map<String, Integer>> table(PokemonBattle var0) {
      return (Map)BY_BATTLE.computeIfAbsent(var0.getBattleId(), (var0x) -> new LinkedHashMap());
   }

   private static void push(PokemonBattle var0) {
      ArrayList var1 = new ArrayList();
      LinkedHashMap<String, Map<String, Integer>> var2;
      synchronized(BY_BATTLE) {
         var2 = new LinkedHashMap(table(var0));
      }

      for(Map.Entry var4 : var2.entrySet()) {
         ArrayList var5 = new ArrayList();
         ArrayList var6 = new ArrayList();

         for(String var8 : STAGE_IDS) {
            int var9 = (Integer)((Map)var4.getValue()).getOrDefault(var8, 0);
            if (var9 != 0) {
               var5.add(var8);
               var6.add(var9);
            }
         }

         var1.add(new BattleStageS2CPayload.SlotStage((String)var4.getKey(), var5, var6));
      }

      String var11 = signature(var1);
      if (!var11.equals(lastSig) || !var0.getBattleId().equals(lastBattle)) {
         lastSig = var11;
         lastBattle = var0.getBattleId();
         int var12 = send(var0, new BattleStageS2CPayload(var1));
         ++pushes;
         if (logged < 20) {
            ++logged;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 段位同步 槽位={} 签名=[{}] 收包玩家={} 个 累计={} 包", new Object[]{var1.size(), var11, var12, pushes});
         }

      }
   }

   private static void pushEmptyOnce(PokemonBattle var0) {
      if (emptied < 1) {
         ++emptied;
         int var1 = send(var0, new BattleStageS2CPayload(List.of()));
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克玩法闸=关 段位行清空并停发 收包玩家={} 个", var1);
      }
   }

   private static String signature(List<BattleStageS2CPayload.SlotStage> var0) {
      StringBuilder var1 = new StringBuilder();

      for(BattleStageS2CPayload.SlotStage var3 : var0) {
         if (var1.length() > 0) {
            var1.append(';');
         }

         var1.append(var3.slot()).append('=').append(var3.statIds()).append(var3.stages());
      }

      return var1.toString();
   }

   private static int send(PokemonBattle var0, BattleStageS2CPayload var1) {
      int var2 = 0;

      for(ServerPlayer var4 : var0.getPlayers()) {
         if (var4 != null) {
            try {
               ServerPlayNetworking.send(var4, var1);
               ++var2;
            } catch (RuntimeException var6) {
            }
         }
      }

      return var2;
   }

   private static int clamp(int var0) {
      return var0 < -99 ? -99 : Math.min(var0, 99);
   }

   private static String slotOf(String var0) {
      String var1 = var0 == null ? "" : var0.trim();
      int var2 = var1.length();

      for(int var3 = 0; var3 < var1.length(); ++var3) {
         char var4 = var1.charAt(var3);
         boolean var5 = var4 >= 'a' && var4 <= 'z' || var4 >= 'A' && var4 <= 'Z' || var4 >= '0' && var4 <= '9';
         if (!var5) {
            var2 = var3;
            break;
         }
      }

      return var1.substring(0, var2).toLowerCase(Locale.ROOT);
   }

   private static String statOf(String var0) {
      String var1 = var0 == null ? "" : var0.trim().toLowerCase(Locale.ROOT);
      return STAGE_IDS.contains(var1) ? var1 : null;
   }

   private static int num(String var0, int var1) {
      try {
         return Integer.parseInt(var0.trim());
      } catch (RuntimeException var3) {
         return var1;
      }
   }
}
