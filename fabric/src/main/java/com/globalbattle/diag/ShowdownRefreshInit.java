package com.globalbattle.diag;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.reactive.ObservableSubscription;
import com.cobblemon.mod.common.battles.runner.ShowdownService;
import com.globalbattle.GlobalBattleCoreMod;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import kotlin.Unit;
import net.fabricmc.api.ModInitializer;

public class ShowdownRefreshInit implements ModInitializer {
   private static final String[] OUR_MOVES = new String[]{"venommark", "rallymark", "stargather", "starfallburst", "cocoonveil"};
   private static final String[] OUR_ABILITIES = new String[]{"huadie", "immortal"};
   private static final String[] OUR_CONDITIONS = new String[]{"attackmark", "buildupmark", "chargemark", "cocoonveil", "dragonbitemark", "immortalwait", "menghua", "photosynthesismark", "poisonmark", "psn", "slowingmark", "spiritmark", "sproutmark", "starmark", "suramark", "thornmark", "tox", "wetmark", "windrisemark"};
   private static final String MSD_CONDITIONS_CLASS = "com.github.yajatkaul.mega_showdown.fabric.datapack.showdown.Conditions";

   public void onInitialize() {
      Consumer var1 = (var0) -> refreshOnce();
      ObservableSubscription var2 = CobblemonEvents.BATTLE_STARTED_PRE.subscribe(Priority.HIGH, var1);
      GlobalBattleCoreMod.LOGGER.info("[GlobalBattle] 引擎刷新钩子已挂(BATTLE_STARTED_PRE, sub={})", var2 != null ? "ok" : "null");
   }

   private static void refreshOnce() {
      try {
         Cobblemon.INSTANCE.getShowdownThread().queue((var0) -> {
            try {
               long var1 = System.nanoTime();
               var0.indicateSpeciesInitialized();
               probe(var0, (System.nanoTime() - var1) / 1000000L);
            } catch (Throwable var3) {
               GlobalBattleCoreMod.LOGGER.warn("[GlobalBattle] 引擎刷新/探针失败: {}", String.valueOf(var3));
            }

            return Unit.INSTANCE;
         });
      } catch (Throwable var1) {
         GlobalBattleCoreMod.LOGGER.warn("[GlobalBattle] 引擎刷新排队失败: {}", String.valueOf(var1));
      }

   }

   private static void probe(ShowdownService var0, long var1) {
      List var3;
      List var4;
      try {
         var3 = names(var0.getRegistryData("move"));
         var4 = names(var0.getRegistryData("ability"));
      } catch (Throwable var6) {
         GlobalBattleCoreMod.LOGGER.warn("[GlobalBattle] 引擎刷新已调用({}ms) 但探针失败: {}", var1, String.valueOf(var6));
         return;
      }

      GlobalBattleCoreMod.LOGGER.info("[GlobalBattle] 引擎刷新完成 耗时={}ms move表={} ability表={} 我方招式{}/{} 我方特性{}/{} 缺失=[{}]", new Object[]{var1, var3.size(), var4.size(), hits(var3, OUR_MOVES), OUR_MOVES.length, hits(var4, OUR_ABILITIES), OUR_ABILITIES.length, missing(var3, OUR_MOVES, var4, OUR_ABILITIES)});
      probeMsdConditions();
   }

   private static void probeMsdConditions() {
      try {
         Class var0 = Class.forName("com.github.yajatkaul.mega_showdown.fabric.datapack.showdown.Conditions");
         Object var1 = var0.getField("INSTANCE").get(null);
         Object var2 = var0.getMethod("getConditionScripts").invoke(var1);
         int var3 = ((Map)var2).size();
         HashSet var4 = new HashSet();

         for(Object var6 : ((Map)var2).keySet()) {
            var4.add(String.valueOf(var6));
         }

         int var12 = hits(new ArrayList(var4), OUR_CONDITIONS);
         StringBuilder var13 = new StringBuilder();

         for(String var10 : OUR_CONDITIONS) {
            if (!var4.contains(var10) && var13.length() < 96) {
               if (var13.length() > 0) {
                  var13.append(',');
               }

               var13.append(var10);
            }
         }

         GlobalBattleCoreMod.LOGGER.info("[GlobalBattle] MSD 条件表 收到={}条 我方{}/{} 未收到=[{}]", new Object[]{var3, var12, OUR_CONDITIONS.length, var13.length() == 0 ? "无" : var13.toString()});
      } catch (Throwable var11) {
         GlobalBattleCoreMod.LOGGER.info("[GlobalBattle] MSD 条件表探针跳过: {}", String.valueOf(var11));
      }

   }

   private static List<String> names(JsonArray var0) {
      ArrayList var1 = new ArrayList();
      if (var0 == null) {
         return var1;
      } else {
         for(JsonElement var3 : var0) {
            if (var3.isJsonObject()) {
               JsonObject var4 = var3.getAsJsonObject();
               String var5 = str(var4, "name");
               if (var5.isEmpty()) {
                  var5 = str(var4, "id");
               }

               if (!var5.isEmpty()) {
                  var1.add(toId(var5));
               }
            }
         }

         return var1;
      }
   }

   private static String str(JsonObject var0, String var1) {
      JsonElement var2 = var0.get(var1);
      return var2 != null && var2.isJsonPrimitive() ? var2.getAsString() : "";
   }

   private static String toId(String var0) {
      return var0 == null ? "" : var0.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
   }

   private static int hits(List<String> var0, String[] var1) {
      int var2 = 0;

      for(String var6 : var1) {
         if (var0.contains(var6)) {
            ++var2;
         }
      }

      return var2;
   }

   private static String missing(List<String> var0, String[] var1, List<String> var2, String[] var3) {
      StringBuilder var4 = new StringBuilder();

      for(String var8 : var1) {
         if (!var0.contains(var8)) {
            append(var4, var8);
         }
      }

      for(String var12 : var3) {
         if (!var2.contains(var12)) {
            append(var4, var12);
         }
      }

      return var4.length() == 0 ? "无" : var4.toString();
   }

   private static void append(StringBuilder var0, String var1) {
      if (var0.length() > 0) {
         var0.append(',');
      }

      if (var0.length() >= 96) {
         var0.append("…");
      } else {
         var0.append(var1);
      }
   }
}
