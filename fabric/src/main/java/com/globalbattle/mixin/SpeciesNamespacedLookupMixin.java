package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.pokemon.Species;
import com.globalbattle.GlobalBattleCoreMod;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PokemonSpecies.class})
public abstract class SpeciesNamespacedLookupMixin {
   private static int logged;

   @Inject(
      method = {"getByName(Ljava/lang/String;)Lcom/cobblemon/mod/common/pokemon/Species;"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private static void globalbattle$namespacedSpeciesName(String name, CallbackInfoReturnable<Species> cir) {
      if (name != null) {
         int colon = name.indexOf(58);
         if (colon >= 0) {
            try {
               cir.setReturnValue(PokemonSpecies.getByIdentifier(ResourceLocation.parse(name)));
            } catch (RuntimeException var4) {
               cir.setReturnValue(null);
            }

         }
      }
   }

   @Inject(
      method = {"getByIdentifier(Lnet/minecraft/util/Identifier;)Lcom/cobblemon/mod/common/pokemon/Species;"},
      at = @At("RETURN"),
      cancellable = true,
      require = 0
   )
   private static void globalbattle$bareSpeciesName(ResourceLocation id, CallbackInfoReturnable<Species> cir) {
      if (cir.getReturnValue() == null) {
         if (id != null && "cobblemon".equals(id.getNamespace())) {
            String path = id.getPath();
            if (!path.isEmpty()) {
               Species found = null;
               int hits = 0;

               for(Species s : PokemonSpecies.getSpecies()) {
                  if (s != null && path.equals(s.getResourceIdentifier().getPath())) {
                     ++hits;
                     if (found == null) {
                        found = s;
                     }

                     if (hits > 1) {
                        break;
                     }
                  }
               }

               if (found != null && hits == 1) {
                  cir.setReturnValue(found);
                  if (logged < 8) {
                     ++logged;
                     GlobalBattleCoreMod.LOGGER.info("[Rocomon] 裸名物种已认 名={} 给了={} 候选={}", new Object[]{path, found.getResourceIdentifier(), hits});
                  }

               }
            }
         }
      }
   }
}
