package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.abilities.Ability;
import com.cobblemon.mod.common.api.abilities.AbilityPool;
import com.cobblemon.mod.common.api.abilities.AbilityTemplate;
import com.cobblemon.mod.common.api.abilities.PotentialAbility;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.abilities.HiddenAbility;
import com.globalbattle.rules.RocoAbilityMap;
import com.globalbattle.rules.RocoOriginalAbility;
import com.globalbattle.rules.SystemSwitches;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Pokemon.class})
public abstract class RocoAbilityGateMixin {
   @Shadow(
      remap = false
   )
   private Ability ability;

   @Inject(
      method = {"getAbility()Lcom/cobblemon/mod/common/api/abilities/Ability;"},
      at = @At("RETURN"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private void rocomon$swapAbilityBySystem(CallbackInfoReturnable<Ability> cir) {
      Ability cur = (Ability)cir.getReturnValue();
      if (cur != null) {
         Pokemon self = (Pokemon)(Object)this;
         if (!RocoOriginalAbility.choosing()) {
            if (!RocoOriginalAbility.manual(self)) {
               long seed = self.getUuid() == null ? 0L : self.getUuid().getMostSignificantBits();
               String slug = RocoAbilityMap.slugOf(self);
               String want = RocoAbilityMap.swapFor(slug, cur.getName(), seed, ownPool(self));
               if (want != null) {
                  AbilityTemplate t = RocoAbilityMap.template(want);
                  if (t != null && t != cur.getTemplate()) {
                     Ability mapped = new Ability(t, cur.getForced(), cur.getPriority());
                     mapped.setIndex$common(cur.getIndex());
                     cir.setReturnValue(mapped);
                  }
               }
            }
         }
      }
   }

   @Inject(
      method = {"initialize()Lcom/cobblemon/mod/common/pokemon/Pokemon;"},
      at = @At("TAIL"),
      remap = false,
      require = 0
   )
   private void rocomon$captureOriginalAbility(CallbackInfoReturnable<Pokemon> cir) {
      RocoOriginalAbility.capture((Pokemon)(Object)this, this.rocomon$fieldAbility());
   }

   @Inject(
      method = {"updateAbility(Lcom/cobblemon/mod/common/api/abilities/Ability;)Lcom/cobblemon/mod/common/api/abilities/Ability;"},
      at = @At("RETURN"),
      remap = false,
      require = 0
   )
   private void rocomon$syncOriginalAfterLegalChange(Ability ability, CallbackInfoReturnable<Ability> cir) {
      if (!SystemSwitches.rocoBattleSystem()) {
         Ability gave = (Ability)cir.getReturnValue();
         RocoOriginalAbility.noteChanged((Pokemon)(Object)this, gave == null ? null : gave.getName());
      }
   }

   private Ability rocomon$fieldAbility() {
      return this.ability;
   }

   private static List<String> ownPool(Pokemon mon) {
      try {
         AbilityPool pool = mon.getForm().getAbilities();
         if (pool == null) {
            return null;
         } else {
            List<String> out = new ArrayList();

            for(PotentialAbility pa : pool) {
               if (pa != null && pa.getTemplate() != null) {
                  String n = pa.getTemplate().getName();
                  if (n != null && !n.isEmpty()) {
                     out.add(pa instanceof HiddenAbility ? "h:" + n : n);
                  }
               }
            }

            return out;
         }
      } catch (Throwable var6) {
         return null;
      }
   }
}
