package com.globalbattle.client.mixin;

import com.globalbattle.GlobalBattleCoreMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(
   targets = {"name.modid.client.WeatherTerrainRenderer"}
)
public abstract class BattleExtrasAtlasWidthWeatherTerrainMixin {
   private static boolean logged;

   @ModifyConstant(
      method = {"render(Lnet/minecraft/class_332;)V"},
      constant = {@Constant(
   intValue = 648
)},
      remap = false,
      require = 0
   )
   private static int rocomon$sheetWidth(int v) {
      if (!logged) {
         logged = true;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] battle-extras 图集宽已抬到 1296 宿主=WeatherTerrainRenderer");
      }

      return 1296;
   }
}
