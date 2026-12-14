package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.pokemon.stats.Stat;
import com.cobblemon.mod.common.pokemon.Species;
import com.globalbattle.rules.ModeProfileResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.HashMap;
import java.util.Map;

@Mixin(Species.class)
public abstract class ModeSpeciesStatsMixin {
   @Inject(method="getBaseStats", at=@At("RETURN"), cancellable=true, remap=false)
   private void rocomon$modeStats(CallbackInfoReturnable<HashMap<Stat, Integer>> cir) {
      HashMap<Stat, Integer> source = cir.getReturnValue();
      if (source == null || source.isEmpty()) return;
      HashMap<Stat, Integer> result = new HashMap<>(source);
      var key = ((Species)(Object)this).getResourceIdentifier();
      if (!"cobblemon".equals(key.getNamespace()) && com.globalbattle.rules.ChromaRoll.supported(key.getPath(),"",java.util.Set.of())) return;
      String species = key.getPath();
      for (Map.Entry<Stat, Integer> entry : source.entrySet()) {
         String id = entry.getKey().getShowdownId();
         int value = ModeProfileResolver.stat(species, id, entry.getValue());
         result.put(entry.getKey(), value);
      }
      cir.setReturnValue(result);
   }
}
