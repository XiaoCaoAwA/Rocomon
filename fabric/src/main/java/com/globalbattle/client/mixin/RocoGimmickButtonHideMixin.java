package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.client.gui.battle.subscreen.BattleGimmickButton;
import com.globalbattle.client.RocoBattleUiState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({BattleGimmickButton.class})
public abstract class RocoGimmickButtonHideMixin {
   @Inject(
      method = "render",
      at = @At("HEAD"),
      cancellable = true,
      remap = false,
      require = 1
   )
   private void rocomon$hideRender(CallbackInfo ci) {
      if (RocoBattleUiState.rocoBattle()) ci.cancel();
   }

   @Inject(
      method = {"isHovered(DD)Z"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false,
      require = 1
   )
   private void rocomon$hideHit(double mouseX, double mouseY, CallbackInfoReturnable<Boolean> cir) {
      if (RocoBattleUiState.rocoBattle()) {
         cir.setReturnValue(false);
      }
   }
}
