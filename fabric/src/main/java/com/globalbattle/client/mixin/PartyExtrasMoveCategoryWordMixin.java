package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.RocoClassBadge;
import com.globalbattle.rules.SystemSwitches;
import com.globalbattle.util.Ids;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"party.extras.cobblemon.client.tooltip.MoveTooltipBuilder"}
)
public abstract class PartyExtrasMoveCategoryWordMixin {
   private static boolean loggedOnce;

   @Inject(
      method = {"getLocalizedCategoryName(Lcom/cobblemon/mod/common/api/moves/MoveTemplate;)Ljava/lang/String;"},
      at = @At("RETURN"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private static void rocomon$useRocoClassWord(MoveTemplate move, CallbackInfoReturnable<String> cir) {
      if (SystemSwitches.rocoBattleSystem()) {
         Integer kind = RocoClassBadge.kindOf(move);
         if (kind != null) {
            String key = "rocomon.move.class." + kind;
            String word = Component.translatable(key).getString();
            if (word != null && !word.isEmpty() && !key.equals(word)) {
               if (!loggedOnce) {
                  loggedOnce = true;
                  GlobalBattleCoreMod.LOGGER.info("[Rocomon] 那一行分类词换成洛克四档 招={} 档={} 词={}（关着洛克玩法时照旧是官方的那一行）", new Object[]{Ids.toId(move.getName()), kind, word});
               }

               cir.setReturnValue(word);
            }
         }
      }
   }
}
