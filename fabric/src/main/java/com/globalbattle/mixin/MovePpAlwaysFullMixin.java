package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.moves.Move;
import com.globalbattle.rules.SystemSwitches;
import com.globalbattle.data.RocoScripts;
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
      method = {"getMaxPp"},
      at = @At("HEAD"),
      cancellable = true,
      require = 0,
      remap = false
   )
   private void globalbattle$rocoPpCap(CallbackInfoReturnable<Integer> cir) {
      if (SystemSwitches.rocoBattleSystem()) {
         com.globalbattle.data.RocoScripts.MoveMeta meta = RocoScripts.move(((Move)(Object)this).getName());
         if (meta != null && meta.energy() >= 1 && meta.energy() <= 10) {
            int[] pp = {0,50,40,30,25,20,16,8,4,2,1};
            cir.setReturnValue(pp[meta.energy()]);
         }
      }
   }
}
