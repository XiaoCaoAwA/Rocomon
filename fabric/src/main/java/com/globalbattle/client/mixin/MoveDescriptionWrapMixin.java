package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.client.gui.summary.widgets.screens.moves.MoveDescriptionScrollList;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.MoveTextWrap;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({MoveDescriptionScrollList.class})
public abstract class MoveDescriptionWrapMixin {
   @Unique
   private static final int globalbattle$BUDGET = 100;
   @Unique
   private static final MoveTextWrap.Width globalbattle$WIDTH = (text) -> Minecraft.getInstance().font.width(text);
   @Unique
   private static int globalbattle$logged;

   @ModifyVariable(
      method = {"setMoveDescription(Lnet/minecraft/class_5250;)V"},
      at = @At("HEAD"),
      argsOnly = true,
      require = 0,
      remap = false
   )
   private MutableComponent globalbattle$insertBreaks(MutableComponent description) {
      if (description == null) {
         return null;
      } else {
         String text = description.getString();
         List<String> lines = MoveTextWrap.wrap(text, globalbattle$WIDTH, 100);
         String broken = String.join(" ", lines);
         int widest = 0;

         for(String line : lines) {
            widest = Math.max(widest, globalbattle$WIDTH.of(line));
         }

         if (globalbattle$logged < 5) {
            ++globalbattle$logged;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 详情页描述折行 原文={}字 折成={}行 最宽={}像素 预算={} 首行={}", new Object[]{text.length(), lines.size(), widest, 100, lines.isEmpty() ? "(空)" : lines.get(0)});
         }

         return broken.equals(text) ? description : Component.literal(broken);
      }
   }
}
