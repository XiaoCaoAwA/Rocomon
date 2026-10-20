package com.globalbattle.client.mixin;

import com.globalbattle.GlobalBattleCoreMod;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"name.modid.client.CustomTooltipRenderer"}
)
public abstract class BattleExtrasTooltipLayoutProbeMixin {
   @Shadow
   private static int cachedIconTooltipUnscaledWidth;
   @Shadow
   private static int cachedIconTooltipUnscaledHeight;
   @Shadow
   private static byte[] cachedIconTooltipLineKinds;
   private static final String[] KIND = new String[]{"空", "默认", "描述", "数值", "效果"};
   private static int logged;

   @Inject(
      method = {"ensureIconTooltipLayoutCache(Ljava/util/List;Lnet/minecraft/class_327;)V"},
      at = @At("RETURN"),
      require = 0,
      remap = false
   )
   private static void rocomon$probe(List<Component> lines, Font font, CallbackInfo ci) {
      if (logged < 4 && lines != null && !lines.isEmpty()) {
         ++logged;
         int inner = cachedIconTooltipUnscaledWidth - 16;
         StringBuilder sb = new StringBuilder();
         int widest = 0;

         for(int i = 0; i < lines.size(); ++i) {
            String s = ((Component)lines.get(i)).getString();
            byte kind = cachedIconTooltipLineKinds != null && i < cachedIconTooltipLineKinds.length ? cachedIconTooltipLineKinds[i] : -1;
            int w = font.width(s);
            widest = Math.max(widest, w);
            sb.append(String.format(" %d/%s/%d%s[%s]", i, kind >= 0 && kind < KIND.length ? KIND[kind] : "?" + kind, w, w > inner ? "!" : "", s.length() > 8 ? s.substring(0, 8) : s));
         }

         GlobalBattleCoreMod.LOGGER.info("[Rocomon] battle-extras 弹窗排版 行数={} 框={}x{} 内宽={} 最宽行={} 差={} 每行[序/行种/量宽/前8字]={}", new Object[]{lines.size(), cachedIconTooltipUnscaledWidth, cachedIconTooltipUnscaledHeight, inner, widest, widest - inner, sb});
      }
   }
}
