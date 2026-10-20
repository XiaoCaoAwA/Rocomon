package com.globalbattle.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(
   targets = {"party.extras.cobblemon.client.gui.TeamAnalyzerScreen"}
)
public class PartyExtrasTeamAnalyzerAtlasMixin {
   @ModifyConstant(
      remap = false,
      require = 0,
      method = {"renderTypeIcon"},
      constant = {@Constant(
   intValue = 324
)}
   )
   private int rocomon$atlasWidth(int v) {
      return 648;
   }
}
