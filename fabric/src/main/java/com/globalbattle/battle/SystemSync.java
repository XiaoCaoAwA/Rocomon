package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.globalbattle.net.SystemSyncS2CPayload;
import com.globalbattle.settings.BattleSystemAccess;
import com.globalbattle.settings.PlayerModes;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class SystemSync {
   private static final Map<UUID, Boolean> SENT = new HashMap();

   private SystemSync() {
   }

   private static boolean value(ServerPlayer var0) {
      PokemonBattle var1 = BattleRegistry.getBattleByParticipatingPlayer(var0);
      return var1 == null ? PlayerModes.roco(var0.getUUID()) : BattleSystemAccess.enabled(var1);
   }

   public static void observe(MinecraftServer var0) {
      HashSet var1 = new HashSet();

      for(ServerPlayer var3 : var0.getPlayerList().getPlayers()) {
         UUID var4 = var3.getUUID();
         var1.add(var4);
         boolean var5 = value(var3);
         if (!SENT.containsKey(var4) || (Boolean)SENT.get(var4) != var5) {
            push(var3, var5);
         }
      }

      SENT.keySet().retainAll(var1);
   }

   public static void onJoin(ServerPlayer var0) {
      push(var0, value(var0));
   }

   private static void push(ServerPlayer var0, boolean var1) {
      if (ServerPlayNetworking.canSend(var0, SystemSyncS2CPayload.ID)) {
         ServerPlayNetworking.send(var0, new SystemSyncS2CPayload(var1));
         SENT.put(var0.getUUID(), var1);
      }
   }
}
