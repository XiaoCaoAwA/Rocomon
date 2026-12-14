package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.net.BattleFieldS2CPayload;
import com.globalbattle.settings.BattleSystemAccess;
import com.globalbattle.settings.ModePolicy;
import com.globalbattle.util.Ids;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import kotlin.Unit;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class FieldSync {
   private static final String FIELD_START = "|-fieldstart|";
   private static final String FIELD_END = "|-fieldend|";
   private static final Map<UUID, String> BY_BATTLE = new LinkedHashMap();
   private static final int MAX_BATTLES = 16;
   private static int logged;
   private static volatile int emptied;

   private FieldSync() {
   }

   public static void observe(PokemonBattle battle, String message) {
      if (battle == null || message == null) return;
      if (!BattleSystemAccess.enabled(battle)) {
         pushEmptyOnce(battle);
         return;
      }
      queueTerrain(battle, message);
   }

   static void queueTerrain(PokemonBattle battle, String message) {
      // Weather has its own instructions and must not overwrite the terrain chip.
      final String next;
      if (message.startsWith(FIELD_START)) {
         String id = Ids.toId(stripFrom(segment(message, FIELD_START.length())));
         if (id.isEmpty()) return;
         next = BattleFieldS2CPayload.TERRAIN + ":" + id;
      } else if (message.startsWith(FIELD_END)) {
         next = "";
      } else {
         return;
      }

      // FieldStart/EndInstruction.invoke only queues the native announcement.
      // Advance the HUD cache at playback, after that same action reaches the queue.
      battle.dispatchGo(() -> {
         if (!battle.getEnded() && ModePolicy.roco(battle.getFormat())) {
            pushIfChanged(battle, next, message);
         }
         return Unit.INSTANCE;
      });
   }

   static String terrain(PokemonBattle battle) {
      synchronized (BY_BATTLE) {
         return BY_BATTLE.getOrDefault(battle.getBattleId(), "");
      }
   }

   private static void pushIfChanged(PokemonBattle var0, String var1, String var2) {
      synchronized(BY_BATTLE) {
         if (var1.equals(terrain(var0))) {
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

      if (var0.getPlayers().isEmpty()) return;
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
