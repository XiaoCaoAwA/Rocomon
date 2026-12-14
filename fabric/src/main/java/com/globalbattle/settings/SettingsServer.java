package com.globalbattle.settings;

import com.globalbattle.battle.SystemSync;
import com.globalbattle.rules.SystemSwitches;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class SettingsServer implements ModInitializer {
   public void onInitialize() {
      WildRatesNetwork.register();
      net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server -> LoadoutSync.reset());
      net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, manager, ok) -> {
         if (ok) LoadoutSync.reset();
      });
      PayloadTypeRegistry.playS2C().register(ModeOffer.ID, ModeOffer.CODEC);
      PayloadTypeRegistry.playC2S().register(ModeAnswer.ID, ModeAnswer.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(ModeAnswer.ID, (var0, var1) -> var1.server().execute(() -> BattleSelection.answer(var1.player(), var0)));
      ServerTickEvents.END_SERVER_TICK.register((ServerTickEvents.EndTick)(var0) -> BattleSelection.sweep());
      PayloadTypeRegistry.playC2S().register(SettingsRequest.ID, SettingsRequest.CODEC);
      PayloadTypeRegistry.playS2C().register(SettingsState.ID, SettingsState.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(SettingsRequest.ID, (var0, var1) -> var1.server().execute(() -> {
            MinecraftServer var2 = var1.server();
            ServerPlayer var3 = var1.player();
            boolean var4 = var3.hasPermissions(2) || var2.isSingleplayerOwner(var3.getGameProfile());
            String var5 = "模式与两套配招按玩家分别保存。";
            if (var0.apply()) {
               PlayerModes.save(var3.getUUID(), var0.roco(), var0.remember());
               // In a world, changing a personal page must never edit server defaults.
               LoadoutSync.forget(var3.getUUID());
               SystemSync.observe(var2);
               var5 = com.cobblemon.mod.common.battles.BattleRegistry.getBattleByParticipatingPlayer(var3) != null
                     ? "偏好已保存，本场结束后切换配招。"
                     : "已切换到" + (var0.roco() ? "洛克" : "宝可梦") + "配招，两套技能分别保存。";
            }

            ServerPlayNetworking.send(var3, new SettingsState(var4, PlayerModes.roco(var3.getUUID()), SystemSwitches.spawnsRoco(), SystemSwitches.spawnsVanilla(), PlayerModes.remembered(var3.getUUID()), var5));
         }));
   }
}
