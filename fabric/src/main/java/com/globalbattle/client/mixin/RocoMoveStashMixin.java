package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.api.moves.categories.DamageCategory;
import com.globalbattle.client.RocoClassBadge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Move.class})
public abstract class RocoMoveStashMixin {
   @Inject(
      method = {"getDamageCategory()Lcom/cobblemon/mod/common/api/moves/categories/DamageCategory;"},
      at = @At("HEAD"),
      require = 0,
      remap = false
   )
   private void globalbattle$stashMove(CallbackInfoReturnable<DamageCategory> cir) {
      RocoClassBadge.stashMove((Move)(Object)this);
   }
}
