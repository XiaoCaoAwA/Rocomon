package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.client.gui.summary.widgets.screens.moves.MoveSwapScreen;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.rules.RocoMoveGate;
import java.util.Iterator;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MoveSwapScreen.class})
public class PartyExtrasMoveSwapGateMixin {
   @Inject(
      method = {"populateCategorizedMoves"},
      at = @At("TAIL"),
      remap = false,
      require = 0
   )
   private void rocomon$dropOffSideCandidates(MoveSwapScreen pane, List<?> slots, Pokemon mon, CallbackInfo ci) {
      if (slots != null && !slots.isEmpty()) {
         Iterator<?> it = slots.iterator();

         while(it.hasNext()) {
            Object o = it.next();

            try {
               MoveSwapScreen.MoveSlot slot = (MoveSwapScreen.MoveSlot)o;
               if (RocoMoveGate.blocked(slot.getMove())) {
                  RocoMoveGate.noteBlocked("换招候选表", slot.getMove().getName());
                  it.remove();
               }
            } catch (Throwable var8) {
            }
         }

      }
   }
}
