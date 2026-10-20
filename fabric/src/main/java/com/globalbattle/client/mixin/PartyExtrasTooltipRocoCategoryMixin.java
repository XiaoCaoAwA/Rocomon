package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.moves.categories.DamageCategory;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.RocoClassBadge;
import com.globalbattle.rules.SystemSwitches;
import com.globalbattle.util.Ids;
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
   targets = {"party.extras.cobblemon.client.CustomTooltipRenderer"}
)
public class PartyExtrasTooltipRocoCategoryMixin {
   private static Integer tooltipKind;
   private static boolean logged;
   private static int iconLog;
   private static String lastPicked;
   private static int pickLog;
   private static final String ROCO_WORD_KEY = "rocomon.move.class.";

   @Inject(
      remap = false,
      require = 0,
      method = {"renderMoveTooltipWithIcons(Lnet/minecraft/class_332;Ljava/util/List;IIILcom/cobblemon/mod/common/api/types/ElementalType;Lcom/cobblemon/mod/common/api/moves/categories/DamageCategory;Z)V"},
      at = @At("HEAD")
   )
   private static void rocomon$pickKind(GuiGraphics ctx, List<Component> lines, int x, int y, int z, ElementalType type, DamageCategory category, boolean flag, CallbackInfo ci) {
      MoveTemplate owner = RocoClassBadge.tooltipOwner();
      Integer kind = null;
      String why;
      if (owner == null) {
         why = "两处弹窗调用点都没交过招";
      } else if (!SystemSwitches.rocoBattleSystem()) {
         why = "洛克玩法关着";
      } else if (owner.getDamageCategory() != category) {
         why = "自洽闸：交进来的那招原生类别≠这一格传的类别";
      } else {
         kind = RocoClassBadge.kindOf(owner);
         why = kind == null ? "那招不归洛克池" : "对上";
      }

      tooltipKind = kind;
      String id = owner == null ? "-" : Ids.toId(owner.getName());
      if (!id.equals(lastPicked) && pickLog < 12) {
         ++pickLog;
         lastPicked = id;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 悬停弹窗这一帧的档位 招={} 这一格传的类别={} 那招自己的类别={} 档={} 判={}（第 {} 次换招）", new Object[]{id, category == null ? "null" : category.getName(), owner == null ? "-" : String.valueOf(owner.getDamageCategory()), kind, why, pickLog});
      }

   }

   @ModifyArg(
      remap = false,
      require = 0,
      index = 1,
      method = {"renderMoveTooltipWithIcons(Lnet/minecraft/class_332;Ljava/util/List;IIILcom/cobblemon/mod/common/api/types/ElementalType;Lcom/cobblemon/mod/common/api/moves/categories/DamageCategory;Z)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_332;method_51433(Lnet/minecraft/class_327;Ljava/lang/String;IIIZ)I",
   ordinal = 2
)
   )
   private static String rocomon$word(String drawn) {
      Integer kind = tooltipKind;
      if (kind == null) {
         return drawn;
      } else {
         String key = "rocomon.move.class." + kind;
         String word = Component.translatable(key).getString();
         if (word != null && !word.isEmpty() && !key.equals(word)) {
            if (!logged) {
               logged = true;
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 悬停弹窗那半格已换洛克档 原生词={} 洛克词={} 档={}（图形与文字读的是同一个数）", new Object[]{drawn, word, kind});
            }

            return word;
         } else {
            return drawn;
         }
      }
   }

   @ModifyArg(
      remap = false,
      require = 0,
      index = 0,
      method = {"renderCategoryIconScaled(Lnet/minecraft/class_332;IILcom/cobblemon/mod/common/api/moves/categories/DamageCategory;F)V"},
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
         if (iconLog < 3) {
            ++iconLog;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 悬停弹窗的分类胶囊改走「修改」那半 档={} 图集={} v={} textureHeight={}（位置与尺寸仍由宿主定）", new Object[]{kind, RocoClassBadge.categoriesSheet(), RocoClassBadge.rowV(kind), 64});
         }

         return RocoClassBadge.categoriesSheet();
      }
   }

   @ModifyArg(
      remap = false,
      require = 0,
      index = 6,
      method = {"renderCategoryIconScaled(Lnet/minecraft/class_332;IILcom/cobblemon/mod/common/api/moves/categories/DamageCategory;F)V"},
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
      method = {"renderCategoryIconScaled(Lnet/minecraft/class_332;IILcom/cobblemon/mod/common/api/moves/categories/DamageCategory;F)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_332;method_25293(Lnet/minecraft/class_2960;IIIIFFIIII)V"
)
   )
   private static int rocomon$textureHeight(int drawn) {
      return tooltipKind == null ? drawn : 64;
   }
}
