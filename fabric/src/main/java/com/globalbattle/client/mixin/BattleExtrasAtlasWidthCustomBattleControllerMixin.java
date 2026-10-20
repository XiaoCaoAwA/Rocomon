package com.globalbattle.client.mixin;

import com.globalbattle.GlobalBattleCoreMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(
   targets = {"name.modid.client.CustomBattleController"}
)
public abstract class BattleExtrasAtlasWidthCustomBattleControllerMixin {
   private static boolean logged;

   @ModifyConstant(
      method = {"renderGimmickTooltip(Lnet/minecraft/class_332;Ljava/lang/Object;II)V", "renderClassicGimmickTooltip(Lnet/minecraft/class_332;Ljava/lang/Object;II)V", "renderSwitchMovesTooltip(Lnet/minecraft/class_332;Ljava/lang/Object;IIII)V", "renderClassicSwitchMovesTooltip(Lnet/minecraft/class_332;Lnet/minecraft/class_327;Ljava/util/List;Ljava/util/List;Ljava/lang/String;Ljava/lang/Integer;Ljava/util/List;II)V", "renderSwitchScreenTypeIcons(Lnet/minecraft/class_332;)V", "renderMoveTypeBadgeIcon(Lnet/minecraft/class_332;Lname/modid/client/CustomBattleController$MoveTileVisualData;IIF)V"},
      constant = {@Constant(
   intValue = 648
)},
      remap = false,
      require = 0
   )
   private static int rocomon$sheetWidth(int v) {
      if (!logged) {
         logged = true;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] battle-extras 图集宽已抬到 1296 宿主=CustomBattleController");
      }

      return 1296;
   }
}
