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
            String var5 = var4 ? "可修改个人模式与全局系统。" : "可以修改个人模式；全局系统由房主或管理员管理。";
            if (var0.apply()) {
               PlayerModes.save(var3.getUUID(), var0.roco(), var0.remember());
               // F8 的系统选择是全局当前系统：它必须立即影响非 PVP 数据读取，
               // 而不是只作为下一场战斗的个人偏好保存。
               if (var4) {
                  SystemSwitches.save(var0.roco(), SystemSwitches.spawnsRoco(), SystemSwitches.spawnsVanilla());
               }

               SystemSync.observe(var2);
               var5 = "已保存，全局系统立即生效；PVP 使用相同系统。";
            }

            ServerPlayNetworking.send(var3, new SettingsState(var4, PlayerModes.roco(var3.getUUID()), SystemSwitches.spawnsRoco(), SystemSwitches.spawnsVanilla(), PlayerModes.remembered(var3.getUUID()), var5));
         }));
   }
}
