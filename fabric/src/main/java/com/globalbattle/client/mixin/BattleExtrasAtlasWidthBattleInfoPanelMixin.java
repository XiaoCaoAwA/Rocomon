package com.globalbattle.client.mixin;

import com.globalbattle.GlobalBattleCoreMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(
   targets = {"name.modid.client.BattleInfoPanelRenderer"}
)
public abstract class BattleExtrasAtlasWidthBattleInfoPanelMixin {
   private static boolean logged;

   @ModifyConstant(
      method = {"renderTypeIcon(Lnet/minecraft/class_332;IILjava/lang/String;F)V", "renderTypeIconScaled(Lnet/minecraft/class_332;IILjava/lang/String;FFI)V"},
      constant = {@Constant(
   intValue = 648
)},
      remap = false,
      require = 0
   )
   private static int rocomon$sheetWidth(int v) {
      if (!logged) {
         logged = true;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] battle-extras 图集宽已抬到 1296 宿主=BattleInfoPanelRenderer");
      }

      return 1296;
   }
}
