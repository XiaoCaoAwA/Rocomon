package com.globalbattle.net;

import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.battle.RocoLedgerSync;
import com.globalbattle.battle.SystemSync;
import com.globalbattle.client.EnergyClientState;
import com.globalbattle.client.FieldClientState;
import com.globalbattle.client.RocoLedgerClientState;
import com.globalbattle.client.StatStageSource;
import com.globalbattle.rules.SystemSwitches;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public class EnergyNetworkInit implements ModInitializer, ClientModInitializer {
   private static boolean registered;

   public void onInitialize() {
      com.globalbattle.battle.EnergySync.init();
      Echo.init();
      register();
      ServerPlayConnectionEvents.JOIN.register((ServerPlayConnectionEvents.Join)(handler, sender, server) -> SystemSync.onJoin(handler.player));
      ServerTickEvents.END_SERVER_TICK.register(SystemSync::observe);
      ServerTickEvents.END_SERVER_TICK.register((ServerTickEvents.EndTick)(server) -> RocoLedgerSync.sweepEnded());
   }

   public void onInitializeClient() {
      com.globalbattle.client.WishButton.init();
      com.globalbattle.client.EchoButton.init();
      register();
      com.globalbattle.client.MoveDetailsClient.init();

      try {
         ClientPlayNetworking.registerGlobalReceiver(BattleEnergyS2CPayload.ID, (payload, context) -> EnergyClientState.replace(payload.slots()));
         ClientPlayNetworking.registerGlobalReceiver(BattleStageS2CPayload.ID, (payload, context) -> StatStageSource.replace(payload.slots()));
         ClientPlayNetworking.registerGlobalReceiver(BattleFieldS2CPayload.ID, (payload, context) -> FieldClientState.replace(payload));
         ClientPlayNetworking.registerGlobalReceiver(SystemSyncS2CPayload.ID, (payload, context) -> context.client().execute(() -> {SystemSwitches.applyRemote(payload.rocoBattle()); com.globalbattle.client.ModeEffectsClient.replace(payload.modeEffects());}));
         ClientPlayNetworking.registerGlobalReceiver(BattleFengxianS2CPayload.ID, (payload, context) -> RocoLedgerClientState.replace(payload.sides()));
         ClientPlayConnectionEvents.JOIN.register((ClientPlayConnectionEvents.Join)(handler, sender, client) -> {
            EnergyClientState.clear();
            StatStageSource.clear();
            FieldClientState.clear();
            RocoLedgerClientState.clear();
         });
         ClientPlayConnectionEvents.DISCONNECT.register((ClientPlayConnectionEvents.Disconnect)(handler, client) -> {SystemSwitches.clearRemote(); com.globalbattle.client.ModeEffectsClient.clear(); com.globalbattle.client.SummaryModeDataAdapter.setViewedMode(null);});
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 客户端能量同步已就绪。");
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 客户端段位同步已就绪。");
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 客户端全场状态同步已就绪。");
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 客户端战斗系统设置同步已就绪。");
      } catch (RuntimeException e) {
         GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 能量载荷接收器注册失败，能量徽章会一直是满的。", e);
      }

   }

   private static synchronized void register() {
      if (!registered) {
         registered = true;

         try {
            PayloadTypeRegistry.playS2C().register(BattleEnergyS2CPayload.ID, BattleEnergyS2CPayload.CODEC);
            PayloadTypeRegistry.playS2C().register(MoveDetailsS2CPayload.ID, MoveDetailsS2CPayload.CODEC);
            PayloadTypeRegistry.playS2C().register(BattleStageS2CPayload.ID, BattleStageS2CPayload.CODEC);
            PayloadTypeRegistry.playS2C().register(BattleFieldS2CPayload.ID, BattleFieldS2CPayload.CODEC);
            PayloadTypeRegistry.playS2C().register(SystemSyncS2CPayload.ID, SystemSyncS2CPayload.CODEC);
            PayloadTypeRegistry.playS2C().register(BattleFengxianS2CPayload.ID, BattleFengxianS2CPayload.CODEC);
         } catch (RuntimeException e) {
            GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 能量同步载荷注册失败。", e);
         }

      }
   }
}
