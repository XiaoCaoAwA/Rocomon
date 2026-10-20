package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.types.tera.TeraType;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.rules.RocoTeraMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Pokemon.class})
public abstract class RocoTeraTypeMixin {
   @Inject(
      method = {"getTeraType()Lcom/cobblemon/mod/common/api/types/tera/TeraType;"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private void rocomon$nativeTeraForRocoType(CallbackInfoReturnable<TeraType> cir) {
      TeraType mapped = RocoTeraMap.nativeTeraFor((Pokemon)(Object)this);
      if (mapped != null) {
         cir.setReturnValue(mapped);
      }

   }
}
