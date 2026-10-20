package com.globalbattle.client.mixin;

import com.globalbattle.GlobalBattleCoreMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(
   targets = {"party.extras.cobblemon.client.SummaryMoveTileRenderer"}
)
public class PartyExtrasMoveTileAtlasMixin {
   private static boolean rocomon$logged;

   @ModifyConstant(
      remap = false,
      require = 0,
      method = {"renderCompactTypeBadge"},
      constant = {@Constant(
   intValue = 648
)}
   )
   private static int rocomon$atlasWidth(int v) {
      if (!rocomon$logged) {
         rocomon$logged = true;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] party_extras 属性球图集宽已抬到 1296 宿主=SummaryMoveTileRenderer（这颗**原来没有证人**：它不生效时屏上是「原生球正常、洛克球整格空白」，与资源被顶掉那一种一模一样，只能靠这一句分开）");
      }

      return 1296;
   }
}
