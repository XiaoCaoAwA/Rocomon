package com.globalbattle.client.mixin;

import com.globalbattle.GlobalBattleCoreMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(
   targets = {"name.modid.client.CustomBattleTileRenderer"}
)
public abstract class BattleExtrasAtlasWidthCustomBattleTileMixin {
   private static boolean logged;

   @ModifyConstant(
      method = {"renderTypeIcons(Lnet/minecraft/class_332;Ljava/util/List;IIFLjava/lang/String;)I"},
      constant = {@Constant(
   intValue = 648
)},
      remap = false,
      require = 0
   )
   private static int rocomon$sheetWidth(int v) {
      if (!logged) {
         logged = true;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] battle-extras 图集宽已抬到 1296 宿主=CustomBattleTileRenderer");
      }

      return 1296;
   }
}
