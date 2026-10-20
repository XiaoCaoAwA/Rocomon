package com.globalbattle.client.mixin;

import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.MoveTextWrap;
import java.util.List;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(
   targets = {"name.modid.client.CustomTooltipRenderer"}
)
public class BattleVanillaTooltipWrapMixin {
   @Unique
   private static final int rocomon$BUDGET = 104;
   @Unique
   private static final MoveTextWrap.Width rocomon$WIDTH = (text) -> Minecraft.getInstance().font.width(text);
   @Unique
   private static int rocomon$logged;

   @ModifyVariable(
      method = {"wrapTextForVanilla(Ljava/lang/String;Lnet/minecraft/class_327;I)Ljava/util/List;"},
      at = @At("HEAD"),
      argsOnly = true,
      require = 0,
      remap = false
   )
   private static String rocomon$insertBreaks(String text) {
      if (text != null && !text.isEmpty()) {
         List<String> lines = MoveTextWrap.wrap(text, rocomon$WIDTH, 104);
         String broken = String.join(" ", lines);
         int widest = 0;

         for(String line : lines) {
            widest = Math.max(widest, rocomon$WIDTH.of(line));
         }

         if (rocomon$logged < 5) {
            ++rocomon$logged;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 战斗弹窗描述折行 原文={}字 折成={}行 最宽={}像素 预算={} 首行={}", new Object[]{text.length(), lines.size(), widest, 104, lines.isEmpty() ? "(空)" : lines.get(0)});
         }

         return broken.equals(text) ? text : broken;
      } else {
         return text;
      }
   }
}
