package com.globalbattle.mixin;

import com.cobblemon.mod.common.item.interactive.ability.AbilityTypeChanger;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.rules.MonRules;
import com.globalbattle.rules.RocoOriginalAbility;
import com.globalbattle.rules.SystemSwitches;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({AbilityTypeChanger.class})
public abstract class RocoAbilityChangerGateMixin {
   @Inject(
      method = {"performChange(Lcom/cobblemon/mod/common/pokemon/Pokemon;)Z"},
      at = @At("HEAD"),
      remap = false,
      require = 0
   )
   private void rocomon$letItemSeeRealAbility(Pokemon pokemon, CallbackInfoReturnable<Boolean> cir) {
      if (pokemon != null) {
         if (SystemSwitches.rocoBattleSystem()) {
            if (MonRules.isRocoSide(pokemon)) {
               RocoOriginalAbility.beginChoice();
            }
         }
      }
   }

   @Inject(
      method = {"performChange(Lcom/cobblemon/mod/common/pokemon/Pokemon;)Z"},
      at = @At("RETURN"),
      remap = false,
      require = 0
   )
   private void rocomon$noteManualChoice(Pokemon pokemon, CallbackInfoReturnable<Boolean> cir) {
      boolean ok = cir.getReturnValueZ();
      String got = pokemon != null && ok ? pokemon.getAbility().getName() : null;
      RocoOriginalAbility.endChoice();
      if (ok && pokemon != null) {
         if (SystemSwitches.rocoBattleSystem()) {
            if (MonRules.isRocoSide(pokemon)) {
               RocoOriginalAbility.noteManual(pokemon, got);
            }
         }
      }
   }
}
