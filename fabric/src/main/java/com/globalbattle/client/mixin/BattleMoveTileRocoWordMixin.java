package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.moves.categories.DamageCategory;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.RocoClassBadge;
import com.globalbattle.rules.SystemSwitches;
import com.globalbattle.util.Ids;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"com.cobblemon.mod.common.client.gui.battle.subscreen.BattleMoveSelection$MoveTile"},
   priority = 1100
)
public class BattleMoveTileRocoWordMixin {
   // Both the fresh and cached Battle Extras tooltips use this queue in 6.1.
   @ModifyArg(method = "renderTooltipAtPosition(Lnet/minecraft/class_332;III[I)V", remap = false,
         require = 0, index = 0, at = @At(value = "INVOKE",
         target = "Lname/modid/client/MoveTooltipOverlayState;queue(Ljava/util/List;ILcom/cobblemon/mod/common/api/types/ElementalType;Lcom/cobblemon/mod/common/api/moves/categories/DamageCategory;III[I)V"))
   private java.util.List<Component> rocomon$privateDetails(java.util.List<Component> lines) {
      return com.globalbattle.client.MoveDetailsClient.details(
            (com.cobblemon.mod.common.client.gui.battle.subscreen.BattleMoveSelection.MoveTile)(Object)this, lines);
   }

   @Shadow(
      remap = false
   )
   public MoveTemplate moveTemplate;
   @Unique
   private static final String rocomon$WORD_KEY = "rocomon.move.class.";
   @Unique
   private static String rocomon$last;
   @Unique
   private static int rocomon$witnessLog;
   @Unique
   private static int rocomon$swapLog;

   @Inject(
      remap = false,
      require = 0,
      method = {"renderTooltipAtPosition(Lnet/minecraft/class_332;III[I)V"},
      at = @At("HEAD")
   )
   private void rocomon$witness(GuiGraphics ctx, int a, int b, int c, int[] d, CallbackInfo ci) {
      MoveTemplate move = this.moveTemplate;
      if (move != null) {
         Integer kind = RocoClassBadge.kindOf(move);
         String id = Ids.toId(move.getName());
         if (!id.equals(rocomon$last) && rocomon$witnessLog < 6) {
            ++rocomon$witnessLog;
            rocomon$last = id;
            DamageCategory cat = move.getDamageCategory();
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 战斗技能格这一招的词要走「修改」 招={} 洛克档={} 原生词={}（第 {} 次换招）", new Object[]{id, kind, cat == null ? "null" : cat.getDisplayName().getString(), rocomon$witnessLog});
         }

      }
   }

   @ModifyArg(
      remap = false,
      require = 0,
      index = 0,
      method = {"renderTooltipAtPosition(Lnet/minecraft/class_332;III[I)V"},
      at = @At(
   value = "INVOKE",
   ordinal = 1,
   target = "Lnet/minecraft/class_2561;method_43470(Ljava/lang/String;)Lnet/minecraft/class_5250;"
)
   )
   private String rocomon$word(String drawn) {
      MoveTemplate move = this.moveTemplate;
      if (drawn != null && move != null && SystemSwitches.rocoBattleSystem()) {
         DamageCategory cat = move.getDamageCategory();
         if (cat == null) {
            return drawn;
         } else {
            String nativeWord = cat.getDisplayName().getString();
            if (nativeWord != null && !nativeWord.isEmpty() && drawn.endsWith(nativeWord)) {
               Integer kind = RocoClassBadge.kindOf(move);
               if (kind == null) {
                  return drawn;
               } else {
                  String key = "rocomon.move.class." + kind;
                  String word = Component.translatable(key).getString();
                  if (word != null && !word.isEmpty() && !key.equals(word)) {
                     if (rocomon$swapLog < 4) {
                        ++rocomon$swapLog;
                        Logger var10000 = GlobalBattleCoreMod.LOGGER;
                        Object[] var10002 = new Object[]{nativeWord, word, kind, drawn, null};
                        String var10005 = drawn.substring(0, drawn.length() - nativeWord.length());
                        var10002[4] = var10005 + word;
                        var10000.info("[Rocomon] 战斗技能格分类词已换 原生词={} 洛克词={} 档={} 整行={}→{}", var10002);
                     }

                     String var8 = drawn.substring(0, drawn.length() - nativeWord.length());
                     return var8 + word;
                  } else {
                     return drawn;
                  }
               }
            } else {
               return drawn;
            }
         }
      } else {
         return drawn;
      }
   }
}
