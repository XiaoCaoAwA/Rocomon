package com.globalbattle.net;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.globalbattle.GlobalBattleCoreMod;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class BattleNetworking {
   private static boolean registered;

   private BattleNetworking() {
   }

   public static synchronized void registerPayloads() {
      if (!registered) {
         registered = true;

         try {
            PayloadTypeRegistry.playS2C().register(BattleMarksS2CPayload.ID, BattleMarksS2CPayload.CODEC);
         } catch (RuntimeException e) {
            GlobalBattleCoreMod.LOGGER.warn("[GlobalBattle] 印记同步载荷注册失败,HUD 印记行不会显示。", e);
         }

      }
   }

   public static void sendToBattle(PokemonBattle battle, BattleMarksS2CPayload payload) {
      if (battle != null) {
         for(ServerPlayer player : battle.getPlayers()) {
            if (player != null) {
               try {
                  if(ServerPlayNetworking.canSend(player,BattleMarksS2CPayload.ID))ServerPlayNetworking.send(player, payload);
               } catch (RuntimeException var5) {
               }
            }
         }

      }
   }
}
