package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.globalbattle.net.SystemSyncS2CPayload;
import com.globalbattle.settings.LoadoutSync;
import com.globalbattle.settings.ModePolicy;
import com.globalbattle.settings.PlayerModes;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class SystemSync {
   private static final Map<UUID, String> SENT = new HashMap();

   private SystemSync() {
   }

   private static boolean value(ServerPlayer var0) {
      PokemonBattle var1 = BattleRegistry.getBattleByParticipatingPlayer(var0);
      return var1 == null ? PlayerModes.roco(var0.getUUID()) : com.globalbattle.settings.ModePolicy.roco(var1.getFormat());
   }

   public static void observe(MinecraftServer var0) {
      HashSet<UUID> var1 = new HashSet<>();

      for(ServerPlayer var3 : var0.getPlayerList().getPlayers()) {
         UUID var4 = var3.getUUID();
         var1.add(var4);
         PokemonBattle battle = BattleRegistry.getBattleByParticipatingPlayer(var3);
         boolean var5 = battle == null ? PlayerModes.roco(var4) : ModePolicy.roco(battle.getFormat());
         if (!(var5 + config(var3)).equals(SENT.get(var4))) {
            push(var3, var5);
         }
         LoadoutSync.observe(var3, var5, battle != null);
      }

      SENT.keySet().retainAll(var1);
      LoadoutSync.retain(var1);
   }

   public static void onJoin(ServerPlayer var0) {
      LoadoutSync.forget(var0.getUUID());
      push(var0, value(var0));
   }

   private static String config(ServerPlayer player) {return com.globalbattle.config.ModeEffectsConfig.fullSnapshot(BattleRegistry.getBattleByParticipatingPlayer(player));}

   private static void push(ServerPlayer var0, boolean var1) {
      if (ServerPlayNetworking.canSend(var0, SystemSyncS2CPayload.ID)) {
         ServerPlayNetworking.send(var0, new SystemSyncS2CPayload(var1, config(var0)));
         SENT.put(var0.getUUID(), var1 + config(var0));
      }
   }
}

