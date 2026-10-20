package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.moves.categories.DamageCategory;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.RocoClassBadge;
import com.globalbattle.rules.SystemSwitches;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"name.modid.client.CustomTooltipRenderer"}
)
public class BattleExtrasTooltipRocoCategoryMixin {
   private static Integer tooltipKind;
   private static String nativeWord;
   private static boolean logged;
   private static boolean iconLogged;
   private static boolean pickedLogged;
   private static final String ROCO_WORD_KEY = "rocomon.move.class.";

   @Inject(
      remap = false,
      require = 0,
      method = {"renderMoveTooltipWithIcons(Lnet/minecraft/class_332;Ljava/util/List;IIILcom/cobblemon/mod/common/api/types/ElementalType;Lcom/cobblemon/mod/common/api/moves/categories/DamageCategory;I)V"},
      at = @At("HEAD")
   )
   private static void rocomon$pickKind(GuiGraphics ctx, List<Component> lines, int x, int y, int z, ElementalType type, DamageCategory category, int layer, CallbackInfo ci) {
      nativeWord = category == null ? null : category.getDisplayName().getString();
      tooltipKind = category != null && SystemSwitches.rocoBattleSystem() ? RocoClassBadge.kindFor(RocoClassBadge.isStatusCategory(category), RocoClassBadge.isSpecialCategory(category)) : null;
      if (!pickedLogged) {
         pickedLogged = true;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 战斗那屏弹窗这一帧 原生类别={} 档={} 换不换={}（档=null 的两种可能：那招不是洛克的 / 那一帧没读到招式）", new Object[]{category == null ? "null" : category.getName(), tooltipKind, tooltipKind != null});
      }

   }

   @ModifyArg(
      remap = false,
      require = 0,
      index = 1,
      method = {"renderMoveTooltipWithIcons(Lnet/minecraft/class_332;Ljava/util/List;IIILcom/cobblemon/mod/common/api/types/ElementalType;Lcom/cobblemon/mod/common/api/moves/categories/DamageCategory;I)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_332;method_51433(Lnet/minecraft/class_327;Ljava/lang/String;IIIZ)I"
)
   )
   private static String rocomon$word(String drawn) {
      Integer kind = tooltipKind;
      String native0 = nativeWord;
      if (kind != null && drawn != null && native0 != null && drawn.equals(native0)) {
         String key = "rocomon.move.class." + kind;
         String word = Component.translatable(key).getString();
         if (word != null && !word.isEmpty() && !key.equals(word)) {
            if (!logged) {
               logged = true;
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 战斗那屏弹窗那半格已换洛克档 原生词={} 洛克词={} 档={}（图形与文字读的是同一个数）", new Object[]{native0, word, kind});
            }

            return word;
         } else {
            return drawn;
         }
      } else {
         return drawn;
      }
   }

   @ModifyArg(
      remap = false,
      require = 0,
      index = 0,
      method = {"renderCategoryIcon(Lnet/minecraft/class_332;IILcom/cobblemon/mod/common/api/moves/categories/DamageCategory;)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_332;method_25293(Lnet/minecraft/class_2960;IIIIFFIIII)V"
)
   )
   private static ResourceLocation rocomon$sheet(ResourceLocation drawn) {
      Integer kind = tooltipKind;
      if (kind == null) {
         return drawn;
      } else {
         if (!iconLogged) {
            iconLogged = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 战斗那屏(带图标档)的分类胶囊走「修改」那半 档={} 图集={} v={} textureHeight={}（位置与尺寸仍由宿主定）", new Object[]{kind, RocoClassBadge.categoriesSheet(), RocoClassBadge.rowV(kind), 64});
         }

         return RocoClassBadge.categoriesSheet();
      }
   }

   @ModifyArg(
      remap = false,
      require = 0,
      index = 6,
      method = {"renderCategoryIcon(Lnet/minecraft/class_332;IILcom/cobblemon/mod/common/api/moves/categories/DamageCategory;)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_332;method_25293(Lnet/minecraft/class_2960;IIIIFFIIII)V"
)
   )
   private static float rocomon$rowOffset(float drawn) {
      Integer kind = tooltipKind;
      return kind == null ? drawn : (float)RocoClassBadge.rowV(kind);
   }

   @ModifyArg(
      remap = false,
      require = 0,
      index = 10,
      method = {"renderCategoryIcon(Lnet/minecraft/class_332;IILcom/cobblemon/mod/common/api/moves/categories/DamageCategory;)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_332;method_25293(Lnet/minecraft/class_2960;IIIIFFIIII)V"
)
   )
   private static int rocomon$textureHeight(int drawn) {
      return tooltipKind == null ? drawn : 64;
   }
}
