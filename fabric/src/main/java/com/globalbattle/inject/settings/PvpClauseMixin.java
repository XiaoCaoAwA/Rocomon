package com.globalbattle.inject.settings;

import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.client.battle.ClientBattleChallenge;
import com.globalbattle.settings.ModePolicy;
import com.globalbattle.settings.SettingsClient;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"com.cobblemon.mod.common.client.gui.interact.battleRequest.BattleConfigureGUI"},
   remap = false
)
public abstract class PvpClauseMixin extends Screen {
   @Shadow
   @Final
   private ClientBattleChallenge activeRequest;

   protected PvpClauseMixin() {
      super(Component.empty());
   }

   @Inject(
      method = {"init", "method_25426"},
      at = @At("TAIL"),
      remap = false
   )
   private void rocomon$clauseButton(CallbackInfo var1) {
      boolean var2 = this.activeRequest != null;
      boolean var3 = var2 ? ModePolicy.roco(this.activeRequest.getBattleFormat()) : SettingsClient.pvpRoco;
      Button var4 = Button.builder(Component.literal("对战条款：" + (var3 ? "洛克条款" : "宝可梦条款")), (var0) -> {
         SettingsClient.pvpRoco = !SettingsClient.pvpRoco;
         var0.setMessage(Component.literal("对战条款：" + (SettingsClient.pvpRoco ? "洛克条款" : "宝可梦条款")));
      }).bounds(this.width / 2 - 100, Math.min(this.height - 25, this.height / 2 + 105), 200, 20).build();
      var4.active = !var2;
      this.addRenderableWidget(var4);
   }

   @ModifyArg(
      method = {"init$lambda$4"},
      index = 1,
      remap = false,
      at = @At(
   value = "INVOKE",
   target = "Lkotlin/jvm/functions/Function2;invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
)
   )
   private static Object rocomon$format(Object var0) {
      Object var10000;
      if (var0 instanceof BattleFormat var1) {
         var10000 = ModePolicy.format(var1, SettingsClient.pvpRoco);
      } else {
         var10000 = var0;
      }

      return var10000;
   }
}
