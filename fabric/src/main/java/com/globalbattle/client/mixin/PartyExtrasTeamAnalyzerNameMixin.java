package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.types.ElementalType;
import com.globalbattle.client.RocoTypeMatchup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"party.extras.cobblemon.client.gui.TeamAnalyzerScreen"}
)
public class PartyExtrasTeamAnalyzerNameMixin {
   @Inject(
      remap = false,
      require = 0,
      method = {"formatTypeName"},
      at = @At("RETURN"),
      cancellable = true
   )
   private void rocomon$nameRocoType(String raw, CallbackInfoReturnable<String> cir) {
      if (RocoTypeMatchup.isRocoName(raw)) {
         ElementalType t = RocoTypeMatchup.byName(raw);
         if (t != null) {
            String shown = t.getDisplayName().getString();
            if (shown != null && !shown.isEmpty()) {
               cir.setReturnValue(shown);
            }

         }
      }
   }

   @Inject(
      remap = false,
      require = 0,
      method = {"getElementalTypeFromName(Ljava/lang/String;)Lcom/cobblemon/mod/common/api/types/ElementalType;"},
      at = @At("RETURN"),
      cancellable = true
   )
   private void rocomon$typeFromRocoName(String raw, CallbackInfoReturnable<ElementalType> cir) {
      if (cir.getReturnValue() == null) {
         ElementalType t = RocoTypeMatchup.byName(raw);
         if (t != null) {
            cir.setReturnValue(t);
         }

      }
   }
}
