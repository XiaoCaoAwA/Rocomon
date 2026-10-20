package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.moves.Move;
import com.globalbattle.rules.SystemSwitches;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Move.class})
public abstract class MovePpAlwaysFullMixin {
   @Shadow(
      remap = false
   )
   public abstract int getMaxPp();

   @Inject(
      method = {"getCurrentPp"},
      at = @At("HEAD"),
      cancellable = true,
      require = 0,
      remap = false
   )
   private void globalbattle$ppAlwaysFull(CallbackInfoReturnable<Integer> cir) {
      if (SystemSwitches.rocoBattleSystem()) {
         cir.setReturnValue(this.getMaxPp());
      }
   }
}
