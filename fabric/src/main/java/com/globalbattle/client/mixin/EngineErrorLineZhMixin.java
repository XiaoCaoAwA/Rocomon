package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.globalbattle.GlobalBattleCoreMod;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PokemonBattle.class})
public class EngineErrorLineZhMixin {
   private static boolean loggedOnce;

   @Inject(
      method = {"createUnimplemented$common"},
      at = @At("RETURN"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private void rocomon$zhForEngineError(BattleMessage message, CallbackInfoReturnable<Component> cir) {
      if (message != null && "error".equals(message.getId())) {
         String raw = message.getRawMessage();
         if (raw != null) {
            if (!loggedOnce) {
               loggedOnce = true;
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 引擎回了一行没解释的机器行，屏上改成中文 原文={}（Cobblemon 对 Showdown 的 error 那族没有解释器；日志里那条 LOGGER.error 照打）", raw);
            }

            MutableComponent zh = Component.literal(chineseFor(raw)).withStyle(ChatFormatting.RED);
            cir.setReturnValue(zh);
         }
      }
   }

   private static String chineseFor(String raw) {
      int at = raw.indexOf("Can't move: ");
      String why = at >= 0 ? raw.substring(at + "Can't move: ".length()).trim() : raw;
      int by = why.indexOf(" for ");
      String mv = by >= 0 ? why.substring(by + 5).trim() : "";
      if (why.startsWith("You can't choose a target for ") && !mv.isEmpty()) {
         return "「" + mv + "」这一招不需要选目标，这一回合用不了。";
      } else if (why.endsWith(" needs a target") && !mv.isEmpty()) {
         return "「" + mv + "」要先选一个目标。";
      } else if (why.startsWith("Invalid target for ") && !mv.isEmpty()) {
         return "「" + mv + "」的目标无效。";
      } else {
         int cu = why.indexOf(" can't use ");
         if (cu >= 0) {
            String var10000 = why.substring(cu + " can't use ".length());
            return "这一回合用不了「" + var10000.trim() + "」。";
         } else {
            return "这一招现在用不了（引擎拒绝了）：" + why;
         }
      }
   }
}
