package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.types.tera.TeraType;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.rules.RocoTeraMap;
import com.globalbattle.types.RocoTypes;
import com.cobblemon.mod.common.api.types.tera.TeraTypes;
import com.cobblemon.mod.common.util.MiscUtilsKt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Pokemon.class})
public abstract class RocoTeraTypeMixin {
   @Inject(
      method = {"getTeraType()Lcom/cobblemon/mod/common/api/types/tera/TeraType;"},
      at = @At("RETURN"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private void rocomon$nativeTeraForRocoType(CallbackInfoReturnable<TeraType> cir) {
      // Only translate generated Roco types. The getter is also used by the
      // save and sync codecs, so a shard's actual selection must survive here.
      TeraType stored = cir.getReturnValue();
      if (stored == null) return;
      if (!RocoTypes.isRocoTera(stored.getId())) return;
      Pokemon mon = (Pokemon)(Object)this;
      TeraType mapped = RocoTeraMap.nativeTeraFor(mon);
      // Older builds could roll a Roco-only type even for an ordinary Pokemon.
      // Use its stable species type, independent of a temporary Mega form.
      if (mapped == null && mon.getSpecies() != null) {
         var type = mon.getSpecies().getPrimaryType();
         if (type != null) mapped = TeraTypes.get(MiscUtilsKt.cobblemonResource(type.getShowdownId()));
      }
      if (mapped != null && !RocoTypes.isRocoTera(mapped.getId())) cir.setReturnValue(mapped);

   }
}
