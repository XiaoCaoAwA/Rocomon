package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.rules.RocoMoveGate;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Pokemon.class})
public abstract class RocoRelearnableGateMixin {
   @Inject(
      method = {"getRelearnableMoves()Ljava/lang/Iterable;"},
      at = @At("RETURN"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private void rocomon$hideBlockedRelearnables(CallbackInfoReturnable<Iterable<MoveTemplate>> cir) {
      Iterable<MoveTemplate> got = (Iterable)cir.getReturnValue();
      if (got != null) {
         List<MoveTemplate> kept = new ArrayList();
         boolean blockedAny = false;

         for(MoveTemplate t : got) {
            if (t != null) {
               if (RocoMoveGate.blocked(t)) {
                  blockedAny = true;
                  RocoMoveGate.noteBlocked("回忆候选表", t.getName());
               } else {
                  kept.add(t);
               }
            }
         }

         if (blockedAny) {
            cir.setReturnValue(kept);
         }

      }
   }
}
