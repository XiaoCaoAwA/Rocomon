package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.client.gui.battle.subscreen.BattleShiftButton;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.rules.SystemSwitches;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({BattleShiftButton.class})
public abstract class RocoShiftButtonHideMixin {
   private static boolean rocomon$logged;

   @Inject(
      method = {"render(Lnet/minecraft/class_332;IIF)V"},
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
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] shift 那一枚变身钮已摘（绘制与命中两面都摘，洛克玩法开着）");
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
