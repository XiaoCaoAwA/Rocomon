package com.globalbattle.client.mixin;

import com.globalbattle.GlobalBattleCoreMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(
   targets = {"name.modid.client.BattleEntityOverlayRenderer"}
)
public abstract class BattleExtrasAtlasWidthEntityOverlayMixin {
   private static boolean logged;

   @ModifyConstant(
      remap = false,
      require = 0,
      method = {"renderTypeIcons(Lnet/minecraft/class_4587;Ljava/util/List;ZZILname/modid/client/BattleEntityOverlayRenderer$MatchedBattlePokemon;)V"},
      constant = {@Constant(
   floatValue = 648.0F
)}
   )
   private static float rocomon$bigSheetWidth(float v) {
      if (!logged) {
         logged = true;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] battle-extras 图集宽已抬到 1296 宿主=BattleEntityOverlayRenderer");
      }

      return 1296.0F;
   }
}
