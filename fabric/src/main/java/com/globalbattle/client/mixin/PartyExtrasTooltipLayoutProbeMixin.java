package com.globalbattle.client.mixin;

import com.globalbattle.GlobalBattleCoreMod;
import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"party.extras.cobblemon.client.CustomTooltipRenderer"}
)
public class PartyExtrasTooltipLayoutProbeMixin {
   private static int budget;

   @Inject(
      remap = false,
      require = 0,
      method = {"getLayout(Lnet/minecraft/class_327;Ljava/util/List;)Lparty/extras/cobblemon/client/CustomTooltipRenderer$TooltipLayout;"},
      at = @At("RETURN")
   )
   private static void rocomon$probe(Font tr, List<? extends Component> lines, CallbackInfoReturnable<?> cir) {
      if (budget < 4) {
         ++budget;
         Object layout = cir.getReturnValue();
         StringBuilder sb = new StringBuilder();
         int max = -1;
         int[] widths = null;

         try {
            Class<?> c = layout == null ? null : layout.getClass();
            Field w = c == null ? null : c.getDeclaredField("maxWidth");
            Field lw = c == null ? null : c.getDeclaredField("lineWidths");
            if (w != null) {
               w.setAccessible(true);
               max = w.getInt(layout);
            }

            if (lw != null) {
               lw.setAccessible(true);
               widths = (int[])lw.get(layout);
            }
         } catch (Exception e) {
            sb.append("读不到布局(").append(e.getClass().getSimpleName()).append(") ");
         }

         int widest = 0;
         int recomputed = 0;
         if (widths != null) {
            for(int i = 0; i < widths.length; ++i) {
               if (widths[i] > widest) {
                  widest = widths[i];
               }
            }
         }

         sb.append("行数=").append(lines == null ? -1 : lines.size()).append(" 框宽=").append(max).append(" 缓存里最宽行=").append(widest).append(" 差=").append(max >= 0 && widths != null ? String.valueOf(max - widest) : "?").append(" 布局哈希=").append(layout == null ? "-" : Integer.toHexString(System.identityHashCode(layout))).append(" 行表哈希=").append(lines == null ? "-" : Integer.toHexString(System.identityHashCode(lines)));
         if (lines != null && tr != null) {
            for(int i = 0; i < lines.size(); ++i) {
               Component line = (Component)lines.get(i);
               String t = line == null ? "" : line.getString();
               int now = line == null ? 0 : tr.width(line.getVisualOrderText());
               if (now > recomputed) {
                  recomputed = now;
               }

               sb.append(" | ").append(i).append(':').append(now).append(':').append(t.length() > 8 ? t.substring(0, 8) : t);
            }

            sb.append(" || 现算最宽=").append(recomputed).append(" 与缓存差=").append(widths == null ? "?" : String.valueOf(recomputed - widest));
         }

         GlobalBattleCoreMod.LOGGER.info("[Rocomon] party-extras 弹窗排版 {}（第 {} 次，共放行 4 次；差/与缓存差 任一为正 = 那一行出框）", sb, budget);
      }
   }
}
