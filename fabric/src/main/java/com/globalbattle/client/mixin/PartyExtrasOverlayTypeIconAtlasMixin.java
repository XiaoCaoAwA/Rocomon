package com.globalbattle.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(
   targets = {"com.cobblemon.mod.common.client.gui.PartyOverlay"}
)
public class PartyExtrasOverlayTypeIconAtlasMixin {
   @ModifyConstant(
      remap = false,
      require = 0,
      method = {"cobblemon_party_extras$renderTypeIcon(Lnet/minecraft/class_332;IILcom/cobblemon/mod/common/api/types/ElementalType;)V"},
      constant = {@Constant(
   intValue = 324
)}
   )
   private static int rocomon$atlasWidth(int v) {
      return 648;
   }
}
