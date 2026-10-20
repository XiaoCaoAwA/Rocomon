package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.rules.RocoMoveGate;
import com.globalbattle.rules.SystemSwitches;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({Pokemon.class})
public abstract class RocoExchangeHiddenMoveMixin {
   private static int rocomon$logged = 0;

   @ModifyVariable(
      method = {"exchangeMove(Lcom/cobblemon/mod/common/api/moves/MoveTemplate;Lcom/cobblemon/mod/common/api/moves/MoveTemplate;)Z"},
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0,
      remap = false,
      require = 0
   )
   private MoveTemplate rocomon$swapOutHiddenSlot(MoveTemplate old) {
      if (old == null && !SystemSwitches.rocoBattleSystem()) {
         Pokemon self = (Pokemon)(Object)this;
         MoveTemplate gone = RocoMoveGate.hiddenIn(self);
         if (gone == null) {
            return old;
         } else {
            if (rocomon$logged < 8) {
               ++rocomon$logged;
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 那一格画成空位的招被让位 藏起来={} 宠={} 洛克玩法={}", new Object[]{gone.getName(), self.getSpecies().getName(), SystemSwitches.rocoBattleSystem()});
            }

            return gone;
         }
      } else {
         return old;
      }
   }
}
