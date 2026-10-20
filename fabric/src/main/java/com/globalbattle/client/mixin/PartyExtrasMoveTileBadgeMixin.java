package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.moves.categories.DamageCategory;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.RocoClassBadge;
import com.globalbattle.client.RocoCost;
import com.globalbattle.client.RocoCostBadge;
import com.globalbattle.rules.SystemSwitches;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"party.extras.cobblemon.client.SummaryMoveTileRenderer"},
   remap = false
)
public class PartyExtrasMoveTileBadgeMixin {
   private static final int STAR_DX = 6;
   private static final int STAR_DY = 3;
   private static Integer rocoRow;
   private static int starLog;
   private static int badgeLog;
   private static final String rocomon$BLITK = "Lcom/cobblemon/mod/common/api/gui/GuiUtilsKt;blitk(Lnet/minecraft/class_4587;Lnet/minecraft/class_2960;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;ZF)V";

   @Inject(
      method = {"renderTile(Lnet/minecraft/class_332;IIIILcom/cobblemon/mod/common/api/moves/MoveTemplate;Lcom/cobblemon/mod/common/api/types/ElementalType;Ljava/lang/String;Lcom/cobblemon/mod/common/pokemon/Pokemon;ZZZ)V"},
      at = @At("HEAD"),
      require = 0,
      remap = false
   )
   private static void rocomon$stashMoveForCategory(GuiGraphics context, int x, int y, int width, int height, MoveTemplate move, ElementalType type, String pp, Pokemon mon, boolean a, boolean b, boolean c, CallbackInfo ci) {
      RocoClassBadge.stashTemplate(move);
   }

   @Inject(
      method = {"renderCompactCategoryIcon(Lnet/minecraft/class_332;Lcom/cobblemon/mod/common/api/moves/categories/DamageCategory;FF)V"},
      at = @At("HEAD"),
      require = 0,
      remap = false
   )
   private static void rocomon$pickRow(GuiGraphics context, DamageCategory category, float x, float y, CallbackInfo ci) {
      Integer row = null;
      if (SystemSwitches.rocoBattleSystem()) {
         row = RocoClassBadge.kindFor(RocoClassBadge.isStatusCategory(category), RocoClassBadge.isSpecialCategory(category));
      }

      rocoRow = row;
      if (row != null && badgeLog < 3) {
         ++badgeLog;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] party_extras 分类图标改走「修改」那半 原生类别={} 洛克档={} 锚点=({},{}) 图集={} v={} textureHeight={}（尺寸/位置由宿主自己定）", new Object[]{category == null ? "null" : category.getName(), row, Math.round(x), Math.round(y), RocoClassBadge.categoriesSheet(), RocoClassBadge.rowV(row), 64});
      }

   }

   @ModifyArg(
      method = {"renderCompactCategoryIcon(Lnet/minecraft/class_332;Lcom/cobblemon/mod/common/api/moves/categories/DamageCategory;FF)V"},
      at = @At(
   value = "INVOKE",
   target = "Lcom/cobblemon/mod/common/api/gui/GuiUtilsKt;blitk(Lnet/minecraft/class_4587;Lnet/minecraft/class_2960;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;ZF)V"
),
      index = 1,
      require = 0,
      remap = false
   )
   private static ResourceLocation rocomon$sheet(ResourceLocation drawn) {
      return rocoRow == null ? drawn : RocoClassBadge.categoriesSheet();
   }

   @ModifyArg(
      method = {"renderCompactCategoryIcon(Lnet/minecraft/class_332;Lcom/cobblemon/mod/common/api/moves/categories/DamageCategory;FF)V"},
      at = @At(
   value = "INVOKE",
   target = "Lcom/cobblemon/mod/common/api/gui/GuiUtilsKt;blitk(Lnet/minecraft/class_4587;Lnet/minecraft/class_2960;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;ZF)V"
),
      index = 7,
      require = 0,
      remap = false
   )
   private static Number rocomon$rowOffset(Number drawn) {
      Integer row = rocoRow;
      return (Number)(row == null ? drawn : RocoClassBadge.rowV(row));
   }

   @ModifyArg(
      method = {"renderCompactCategoryIcon(Lnet/minecraft/class_332;Lcom/cobblemon/mod/common/api/moves/categories/DamageCategory;FF)V"},
      at = @At(
   value = "INVOKE",
   target = "Lcom/cobblemon/mod/common/api/gui/GuiUtilsKt;blitk(Lnet/minecraft/class_4587;Lnet/minecraft/class_2960;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;ZF)V"
),
      index = 9,
      require = 0,
      remap = false
   )
   private static Number rocomon$textureHeight(Number drawn) {
      return (Number)(rocoRow == null ? drawn : 64);
   }

   @Inject(
      method = {"renderTile(Lnet/minecraft/class_332;IIIILcom/cobblemon/mod/common/api/moves/MoveTemplate;Lcom/cobblemon/mod/common/api/types/ElementalType;Ljava/lang/String;Lcom/cobblemon/mod/common/pokemon/Pokemon;ZZZ)V"},
      at = @At("TAIL"),
      require = 0,
      remap = false
   )
   private static void rocomon$energyStar(GuiGraphics context, int x, int y, int width, int height, MoveTemplate move, ElementalType type, String pp, Pokemon mon, boolean a, boolean b, boolean c, CallbackInfo ci) {
      if (SystemSwitches.rocoBattleSystem()) {
         if (move != null && pp != null && !pp.isEmpty()) {
            int cost = RocoCost.ofTemplate(move);
            if (cost > 0) {
               int textW = Math.max(1, Math.round((float)Minecraft.getInstance().font.width(pp) * 0.68F));
               int textX = x + width - 5 - textW;
               int textY = y + height - 8;
               int cx = textX - 6;
               int cy = textY + 3;
               RocoCostBadge.drawStar(context, cx, cy);
               if (starLog < 3) {
                  ++starLog;
                  GlobalBattleCoreMod.LOGGER.info("[Rocomon] party_extras 能耗星 格=({},{}) 尺寸=({}x{}) 数字锚点=({},{}) 星心=({},{}) 能耗={}", new Object[]{x, y, width, height, textX, textY, cx, cy, cost});
               }

            }
         }
      }
   }
}
