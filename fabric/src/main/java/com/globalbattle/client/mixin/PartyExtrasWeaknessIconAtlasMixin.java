package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.client.gui.summary.Summary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(
   value = {Summary.class},
   priority = 1100
)
public class PartyExtrasWeaknessIconAtlasMixin {
   @ModifyArg(
      remap = false,
      require = 0,
      method = {"renderSmallTypeIcon"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_332;method_25290(Lnet/minecraft/class_2960;IIFFIIII)V"
),
      index = 7
   )
   private int rocomon$atlasWidth(int v) {
      return 648;
   }
}
