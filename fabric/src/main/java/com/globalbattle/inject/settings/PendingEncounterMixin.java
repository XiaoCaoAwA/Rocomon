package com.globalbattle.inject.settings;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.globalbattle.settings.BattleSelection;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {PokemonEntity.class},
   remap = false
)
public abstract class PendingEncounterMixin {
   @Inject(
      method = {"forceBattle"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void rocomon$waitForChoice(ServerPlayer var1, CallbackInfoReturnable<Boolean> var2) {
      if (BattleSelection.hasPending(var1.getUUID())) {
         var2.setReturnValue(false);
      }

   }
}
