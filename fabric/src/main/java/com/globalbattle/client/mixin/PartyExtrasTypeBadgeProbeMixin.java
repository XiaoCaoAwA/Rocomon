package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.RocoTypeSheet;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"party.extras.cobblemon.client.SummaryMoveTileRenderer"}
)
public class PartyExtrasTypeBadgeProbeMixin {
   private static int rocomon$tileLog;
   private static int rocomon$badgeLog;

   @Inject(
      remap = false,
      require = 0,
      method = {"renderSummaryTile"},
      at = @At("HEAD")
   )
   private static void rocomon$probeTile(GuiGraphics ctx, int x, int y, int w, int h, MoveTemplate move, int i7, int i8, ElementalType type, Pokemon pokemon, boolean b1, boolean b2, boolean b3, CallbackInfo ci) {
      if (rocomon$tileLog < 4) {
         ++rocomon$tileLog;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 详情页那一栏进宿主渲染器 招式={} 系={} 贴图列={} 三个旗={}{}{}", new Object[]{move == null ? "null" : move.getName(), type == null ? "null" : type.getName(), type == null ? -1 : type.getTextureXMultiplier(), b1, b2, b3});
      }
   }

   @Inject(
      remap = false,
      require = 0,
      method = {"renderCompactTypeBadge(Lnet/minecraft/class_332;Lcom/cobblemon/mod/common/api/types/ElementalType;II)V"},
      at = @At("HEAD")
   )
   private static void rocomon$probeBadge(GuiGraphics ctx, ElementalType type, int x, int y, CallbackInfo ci) {
      if (rocomon$badgeLog < 4) {
         ++rocomon$badgeLog;
         int sheetW = RocoTypeSheet.bigWidth();
         RocoTypeSheet.logOnce("party_extras 属性球那一格");
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 属性球这一格真被调用 系={} 贴图列={} 算出的 u={} 画在({},{}) 图集宽={} ⇒ u 落在{}（宽 648 时第 18 列起就在图外 = 球不画）", new Object[]{type == null ? "null" : type.getName(), type == null ? -1 : type.getTextureXMultiplier(), type == null ? -1 : type.getTextureXMultiplier() * 36, x, y, sheetW, sheetW > 0 && type != null && type.getTextureXMultiplier() * 36 + 36 > sheetW ? "图外" : "图内"});
      }
   }
}
