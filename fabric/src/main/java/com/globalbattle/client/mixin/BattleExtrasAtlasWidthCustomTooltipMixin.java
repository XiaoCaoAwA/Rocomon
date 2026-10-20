package com.globalbattle.client.mixin;

import com.globalbattle.GlobalBattleCoreMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(
   targets = {"name.modid.client.CustomTooltipRenderer"}
)
public abstract class BattleExtrasAtlasWidthCustomTooltipMixin {
   private static boolean loggedSmall;
   private static boolean loggedBig;

   @ModifyArg(
      remap = false,
      require = 0,
      method = {"renderTypeIcon(Lnet/minecraft/class_332;IILcom/cobblemon/mod/common/api/types/ElementalType;)V", "renderTypeIconSmall(Lnet/minecraft/class_332;IILcom/cobblemon/mod/common/api/types/ElementalType;)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_332;method_25293(Lnet/minecraft/class_2960;IIIIFFIIII)V"
),
      index = 9
   )
   private static int rocomon$smallSheetWidth(int v) {
      if (!loggedSmall) {
         loggedSmall = true;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] battle-extras 小图集宽已抬到 648 宿主=CustomTooltipRenderer");
      }

      return 648;
   }

   @ModifyArg(
      remap = false,
      require = 0,
      method = {"renderTypeIconLarge(Lnet/minecraft/class_332;IILcom/cobblemon/mod/common/api/types/ElementalType;)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_332;method_25293(Lnet/minecraft/class_2960;IIIIFFIIII)V"
),
      index = 9
   )
   private static int rocomon$bigSheetWidth(int v) {
      if (!loggedBig) {
         loggedBig = true;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] battle-extras 图集宽已抬到 1296 宿主=CustomTooltipRenderer");
      }

      return 1296;
   }
}
