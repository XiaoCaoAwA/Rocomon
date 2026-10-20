package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.moves.categories.DamageCategory;
import com.cobblemon.mod.common.client.gui.MoveCategoryIcon;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.RocoClassBadge;
import com.globalbattle.rules.SystemSwitches;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MoveCategoryIcon.class})
public abstract class MoveCategoryIconRocoMixin {
   @Shadow(
      remap = false
   )
   private Number x;
   @Shadow(
      remap = false
   )
   private Number y;
   @Shadow(
      remap = false
   )
   private DamageCategory category;
   @Unique
   private Integer globalbattle$row;
   @Unique
   private boolean globalbattle$logged;

   @Inject(
      method = {"render(Lnet/minecraft/class_332;)V"},
      at = @At("HEAD"),
      require = 0,
      remap = false
   )
   private void globalbattle$pickRow(GuiGraphics context, CallbackInfo ci) {
      Integer row = null;
      if (SystemSwitches.rocoBattleSystem()) {
         row = RocoClassBadge.kindFor(RocoClassBadge.isStatusCategory(this.category), RocoClassBadge.isSpecialCategory(this.category));
      }

      this.globalbattle$row = row;
      if (row != null && !this.globalbattle$logged) {
         this.globalbattle$logged = true;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克分类改走「修改」那半：格序={} 图集={} v={} textureHeight={}，绘制仍由宿主做（锚点({},{}) 尺寸不变）", new Object[]{row, RocoClassBadge.categoriesSheet(), RocoClassBadge.rowV(row), 64, this.x == null ? "-" : String.valueOf(this.x), this.y == null ? "-" : String.valueOf(this.y)});
      }

   }

   @ModifyArg(
      method = {"render(Lnet/minecraft/class_332;)V"},
      require = 0,
      remap = false,
      index = 1,
      at = @At(
   value = "INVOKE",
   target = "Lcom/cobblemon/mod/common/api/gui/GuiUtilsKt;blitk$default(Lnet/minecraft/class_4587;Lnet/minecraft/class_2960;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;ZFILjava/lang/Object;)V"
)
   )
   private ResourceLocation globalbattle$sheet(ResourceLocation drawn) {
      return this.globalbattle$row == null ? drawn : RocoClassBadge.categoriesSheet();
   }

   @ModifyArg(
      method = {"render(Lnet/minecraft/class_332;)V"},
      require = 0,
      remap = false,
      index = 7,
      at = @At(
   value = "INVOKE",
   target = "Lcom/cobblemon/mod/common/api/gui/GuiUtilsKt;blitk$default(Lnet/minecraft/class_4587;Lnet/minecraft/class_2960;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;ZFILjava/lang/Object;)V"
)
   )
   private Number globalbattle$rowOffset(Number drawn) {
      Integer row = this.globalbattle$row;
      return (Number)(row == null ? drawn : RocoClassBadge.rowV(row));
   }

   @ModifyArg(
      method = {"render(Lnet/minecraft/class_332;)V"},
      require = 0,
      remap = false,
      index = 9,
      at = @At(
   value = "INVOKE",
   target = "Lcom/cobblemon/mod/common/api/gui/GuiUtilsKt;blitk$default(Lnet/minecraft/class_4587;Lnet/minecraft/class_2960;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;ZFILjava/lang/Object;)V"
)
   )
   private Number globalbattle$textureHeight(Number drawn) {
      return (Number)(this.globalbattle$row == null ? drawn : 64);
   }
}
