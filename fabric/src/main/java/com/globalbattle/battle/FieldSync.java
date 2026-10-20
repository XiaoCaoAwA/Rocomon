package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.net.BattleFieldS2CPayload;
import com.globalbattle.settings.BattleSystemAccess;
import com.globalbattle.util.Ids;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class FieldSync {
   private static final String WEATHER = "|-weather|";
   private static final String FIELD_START = "|-fieldstart|";
   private static final String FIELD_END = "|-fieldend|";
   private static final String NONE = "none";
   private static final String UPKEEP = "[upkeep]";
   private static final Map<UUID, String> BY_BATTLE = new LinkedHashMap();
   private static final int MAX_BATTLES = 16;
   private static int logged;
   private static volatile int emptied;

   private FieldSync() {
   }

   public static void observe(PokemonBattle var0, String var1) {
      if (var0 != null && var1 != null) {
         if (!BattleSystemAccess.enabled(var0)) {
            pushEmptyOnce(var0);
         } else {
            String var2;
            if (var1.startsWith("|-weather|")) {
               String var3 = segment(var1, "|-weather|".length());
               if (var3.isEmpty()) {
                  return;
               }

               if ("[upkeep]".equalsIgnoreCase(var3) || var1.contains("[upkeep]")) {
                  return;
               }

               var2 = "none".equalsIgnoreCase(var3) ? "" : "weather:" + Ids.toId(var3);
            } else if (var1.startsWith("|-fieldstart|")) {
               String var4 = stripFrom(segment(var1, "|-fieldstart|".length()));
               if (var4.isEmpty()) {
                  return;
               }

               var2 = "terrain:" + Ids.toId(var4);
            } else {
               if (!var1.startsWith("|-fieldend|")) {
                  return;
               }

               var2 = "";
            }

            pushIfChanged(var0, var2, var1);
         }
      }
   }

   private static void pushIfChanged(PokemonBattle var0, String var1, String var2) {
      synchronized(BY_BATTLE) {
         String var3 = (String)BY_BATTLE.get(var0.getBattleId());
         if (var1.equals(var3 == null ? "" : var3)) {
            return;
         }

         BY_BATTLE.put(var0.getBattleId(), var1);
         if (BY_BATTLE.size() > 16) {
            Iterator var5 = BY_BATTLE.entrySet().iterator();

            while(var5.hasNext() && BY_BATTLE.size() > 16 && !((UUID)((Map.Entry)var5.next()).getKey()).equals(var0.getBattleId())) {
               var5.remove();
            }
         }
      }

      int var4 = var1.indexOf(58);
      BattleFieldS2CPayload var8 = var4 <= 0 ? BattleFieldS2CPayload.none() : new BattleFieldS2CPayload(var1.substring(0, var4), var1.substring(var4 + 1));
      int var6 = send(var0, var8);
      if (logged < 8) {
         ++logged;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 全场状态变化 battle={} 现在={} 收包玩家={} 个 原行={}", new Object[]{var0.getBattleId(), var1.isEmpty() ? "无" : var1, var6, brief(var2)});
      }

   }

   private static void pushEmptyOnce(PokemonBattle var0) {
      if (emptied < 1) {
         ++emptied;
         int var1 = send(var0, BattleFieldS2CPayload.none());
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克玩法闸=关 全场角标清空并停发 收包玩家={} 个", var1);
      }
   }

   private static int send(PokemonBattle var0, BattleFieldS2CPayload var1) {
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

   private static String segment(String var0, int var1) {
      int var2 = var0.indexOf(124, var1);
      return (var2 < 0 ? var0.substring(var1) : var0.substring(var1, var2)).trim();
   }

   private static String stripFrom(String var0) {
      int var1 = var0.indexOf(58);
      return var1 >= 0 ? var0.substring(var1 + 1).trim() : var0.trim();
   }

   private static String brief(String var0) {
      return var0.length() <= 120 ? var0 : var0.substring(0, 120) + "…";
   }
}
