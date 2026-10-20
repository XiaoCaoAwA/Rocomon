package com.globalbattle.client.mixin;

import com.globalbattle.GlobalBattleCoreMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(
   targets = {"name.modid.client.WeaknessTooltipRenderer"}
)
public abstract class BattleExtrasAtlasWidthWeaknessTooltipMixin {
   private static boolean logged;

   @ModifyConstant(
      method = {"renderTypeIcon(Lnet/minecraft/class_332;Ljava/lang/String;II)V"},
      constant = {@Constant(
   intValue = 648
)},
      remap = false,
      require = 0
   )
   private static int rocomon$sheetWidth(int v) {
      if (!logged) {
         logged = true;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] battle-extras 图集宽已抬到 1296 宿主=WeaknessTooltipRenderer");
      }

      return 1296;
   }
}
