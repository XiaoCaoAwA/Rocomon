package com.globalbattle.client.mixin;

import com.globalbattle.rules.SystemSwitches;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.cobblemon.mod.common.client.gui.battle.BattleOverlay", remap = false)
public abstract class RocoBattleOverlayGateMixin {
   @Inject(method = "method_25394(Lnet/minecraft/class_332;IIF)V", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
   private void rocomon$hideCobblemonOverlay(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      // 保留 Cobblemon 原生战斗界面；洛克模式不再用方块式替代 HUD。
   }
}
