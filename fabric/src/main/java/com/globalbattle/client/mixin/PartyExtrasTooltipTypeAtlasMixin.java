package com.globalbattle.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;


@Mixin(targets = "party.extras.cobblemon.client.CustomTooltipRenderer", remap = false)
public class PartyExtrasTooltipTypeAtlasMixin {
   @ModifyArg(
      remap = false,
      require = 0,
      method = {"renderTypeIconScaled"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_332;method_25293(Lnet/minecraft/class_2960;IIIIFFIIII)V"
),
      index = 9
   )
   private static int rocomon$tooltipAtlasWidth(int v) {
      return 648;
   }
}
