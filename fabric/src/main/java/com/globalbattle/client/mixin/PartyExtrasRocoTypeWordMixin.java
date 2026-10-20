package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.client.gui.summary.widgets.screens.moves.MoveSwapScreen;
import com.globalbattle.client.RocoTypeFilterWords;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {MoveSwapScreen.class},
   priority = 1100
)
public abstract class PartyExtrasRocoTypeWordMixin {
   @Inject(
      method = {"capitalize(Ljava/lang/String;)Ljava/lang/String;"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private void rocomon$capitalizeRocoWord(String id, CallbackInfoReturnable<String> cir) {
      String word = RocoTypeFilterWords.wordFor(id);
      if (word != null) {
         cir.setReturnValue(word);
      }

   }
}
