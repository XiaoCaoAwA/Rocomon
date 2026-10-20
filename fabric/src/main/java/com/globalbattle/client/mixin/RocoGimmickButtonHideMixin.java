package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.client.gui.battle.subscreen.BattleGimmickButton;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.rules.SystemSwitches;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({BattleGimmickButton.class})
public abstract class RocoGimmickButtonHideMixin {
   private static boolean rocomon$logged;

   @Inject(
      method = {"render(Lnet/minecraft/class_4587;IIF)V"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private void rocomon$hideRender(CallbackInfo ci) {
      if (SystemSwitches.rocoBattleSystem()) {
         ci.cancel();
         if (!rocomon$logged) {
            rocomon$logged = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 变身钮已摘（绘制与命中两面都摘，洛克玩法开着）");
         }

      }
   }

   @Inject(
      method = {"isHovered(DD)Z"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private void rocomon$hideHit(double mouseX, double mouseY, CallbackInfoReturnable<Boolean> cir) {
      if (SystemSwitches.rocoBattleSystem()) {
         cir.setReturnValue(false);
      }
   }
}
