package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.abilities.Ability;
import com.cobblemon.mod.common.api.abilities.AbilityTemplate;
import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.rules.ModeProfileResolver;
import com.globalbattle.rules.RocoAbilityMap;
import com.globalbattle.rules.SystemSwitches;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Pokemon.class)
public abstract class ModePokemonAbilityMixin {
   @Inject(method = "getAbility", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
   private void rocomon$modeAbility(CallbackInfoReturnable<Ability> cir) {
      Pokemon pokemon = (Pokemon)(Object)this;
      if (pokemon.getSpecies() == null) return;
      var profile = ModeProfileResolver.get(pokemon.getSpecies().getResourceIdentifier().getPath(),
          SystemSwitches.rocoBattleSystem() ? ModeProfileResolver.Mode.ROCO : ModeProfileResolver.Mode.POKEMON);
      if (profile.abilities().isEmpty() && SystemSwitches.rocoBattleSystem()) {
         profile = ModeProfileResolver.pokemon(pokemon.getSpecies().getResourceIdentifier().getPath());
      }
      if (profile.abilities().isEmpty()) return;
      AbilityTemplate template = RocoAbilityMap.template(profile.abilities().get(0));
      if (template != null) cir.setReturnValue(new Ability(template, false, Priority.NORMAL));
   }
}

