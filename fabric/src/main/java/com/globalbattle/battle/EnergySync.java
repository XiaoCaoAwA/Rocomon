package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.net.BattleEnergyS2CPayload;
import com.globalbattle.settings.BattleSystemAccess;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class EnergySync {
   private static final String TAG = "|-rocoenergy|";
   private static final int MAX_BATTLES = 8;
   private static final Map<UUID, Map<String, BattleEnergyS2CPayload.SlotEnergy>> BY_BATTLE = Collections.synchronizedMap(new LinkedHashMap<UUID, Map<String, BattleEnergyS2CPayload.SlotEnergy>>(4, 0.75F, false) {
      protected boolean removeEldestEntry(Map.Entry<UUID, Map<String, BattleEnergyS2CPayload.SlotEnergy>> var1) {
         return this.size() > 8;
      }
   });
   private static int logged = 0;
   private static UUID quotaBattle;
   private static int skipLogged;
   private static volatile int emptied;
   private static volatile String LAST_SIG = "";
   private static volatile UUID LAST_BATTLE;

   private EnergySync() {
   }

   public static String capture(PokemonBattle var0, String var1) {
      if (var0 != null && var1 != null && var1.contains("|-rocoenergy|")) {
         try {
            ArrayList var2 = new ArrayList();
            int var3 = 0;

            for(String var7 : var1.split("\n")) {
               int var8 = var7.indexOf("|-rocoenergy|");
               if (var8 < 0) {
                  var2.add(var7);
               } else if (parseInto(var0, var7.substring(var8))) {
                  ++var3;
               }
            }

            if (var3 == 0) {
               return var1;
            } else {
               return String.join("\n", var2);
            }
         } catch (Throwable var9) {
            GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 能量行截获失败: {}", String.valueOf(var9));
            return var1;
         }
      } else {
         return var1;
      }
   }

   private static boolean parseInto(PokemonBattle var0, String var1) {
      String[] var2 = var1.substring("|-rocoenergy|".length()).split("\\|", -1);
      if (var2.length < 4) {
         return false;
      } else {
         String var3 = slotOf(var2[0]);
         if (var3.isEmpty()) {
            return false;
         } else {
            int var4 = num(var2[1], 0);
            int var5 = Math.max(1, num(var2[2], 10));
            int var6 = Math.max(0, num(var2[3], 0));
            ArrayList var7 = new ArrayList();
            ArrayList var8 = new ArrayList();
            if (var2.length >= 5) {
               for(String var12 : var2[4].split(",")) {
                  int var13 = var12.indexOf(58);
                  if (var13 > 0 && var7.size() < 12) {
                     var7.add(var12.substring(0, var13).trim());
                     var8.add(Math.max(0, num(var12.substring(var13 + 1), 0)));
                  }
               }
            }

            Map var16 = (Map)BY_BATTLE.computeIfAbsent(var0.getBattleId(), (var0x) -> new LinkedHashMap());
            synchronized(var16) {
               var16.put(var3, new BattleEnergyS2CPayload.SlotEnergy(var3, var4, var5, var6, var7, var8));
            }

            push(var0, var16);
            return true;
         }
      }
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

   private static int num(String var0, int var1) {
      try {
         return Integer.parseInt(var0.trim());
      } catch (RuntimeException var3) {
         return var1;
      }
   }

   private static void push(PokemonBattle var0, Map<String, BattleEnergyS2CPayload.SlotEnergy> var1) {
      if (!BattleSystemAccess.enabled(var0)) {
         pushEmptyOnce(var0);
      } else {
         ArrayList var2;
         synchronized(var1) {
            var2 = new ArrayList(var1.values());
         }

         UUID var3 = var0.getBattleId();
         if (!var3.equals(quotaBattle)) {
            quotaBattle = var3;
            logged = 0;
            skipLogged = 0;
         }

         String var4 = signature(var2);
         if (var4.equals(LAST_SIG) && var3.equals(LAST_BATTLE)) {
            if (skipLogged < 1) {
               ++skipLogged;
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 能量表签名没变，这一包不发 槽位={} 签名=[{}]", var2.size(), var4);
            }

         } else {
            LAST_SIG = var4;
            LAST_BATTLE = var3;
            BattleEnergyS2CPayload var5 = new BattleEnergyS2CPayload(var2);
            int var6 = 0;

            for(ServerPlayer var8 : var0.getPlayers()) {
               if (var8 != null) {
                  try {
                     ServerPlayNetworking.send(var8, var5);
                     ++var6;
                  } catch (RuntimeException var10) {
                  }
               }
            }

            if (logged < 6) {
               ++logged;
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 能量同步 槽位={} 签名=[{}] 收包玩家={} 个", new Object[]{var2.size(), var4, var6});
            }

         }
      }
   }

   private static void pushEmptyOnce(PokemonBattle var0) {
      if (emptied < 1) {
         ++emptied;
         int var1 = 0;

         for(ServerPlayer var3 : var0.getPlayers()) {
            if (var3 != null) {
               try {
                  ServerPlayNetworking.send(var3, new BattleEnergyS2CPayload(List.of()));
                  ++var1;
               } catch (RuntimeException var5) {
               }
            }
         }

         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克玩法闸=关 能量表清空并停发 收包玩家={} 个", var1);
      }
   }

   private static String signature(List<BattleEnergyS2CPayload.SlotEnergy> var0) {
      StringBuilder var1 = new StringBuilder();

      for(BattleEnergyS2CPayload.SlotEnergy var3 : var0) {
         var1.append(var3.slot()).append('=').append(var3.energy()).append('/').append(var3.max()).append("待").append(var3.pending()).append(Arrays.toString(var3.costs().toArray())).append(Arrays.toString(var3.moveIds().toArray())).append(';');
      }

      return var1.toString();
   }
}
