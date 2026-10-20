package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.rules.MonRules;
import com.globalbattle.rules.RocoAbilityMap;
import com.globalbattle.rules.SystemSwitches;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"party.extras.cobblemon.client.tooltip.AbilityTooltipBuilder"},
   remap = false
)
public class PartyExtrasAbilityTooltipGateMixin {
   private static int logged = 0;
   private static final Set<String> SEEN = Collections.newSetFromMap(new ConcurrentHashMap());

   @Inject(
      method = {"buildAbilityTooltipUncached(Lcom/cobblemon/mod/common/pokemon/Pokemon;)Ljava/util/List;"},
      at = @At("RETURN"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private static void rocomon$onlyCurrentAbility(Pokemon pokemon, CallbackInfoReturnable<List<Component>> cir) {
      if (pokemon != null) {
         if (SystemSwitches.rocoBattleSystem()) {
            if (MonRules.isRocoSide(pokemon)) {
               List<Component> lines = (List)cir.getReturnValue();
               if (lines != null && !lines.isEmpty()) {
                  int blank = -1;

                  for(int i = 0; i < lines.size(); ++i) {
                     Component line = (Component)lines.get(i);
                     if (line != null && line.getString().isEmpty()) {
                        blank = i;
                        break;
                     }
                  }

                  if (blank >= 1) {
                     List<Component> kept = new ArrayList(lines.subList(0, blank));
                     cir.setReturnValue(kept);
                     if (seen(pokemon)) {
                        GlobalBattleCoreMod.LOGGER.info("[Rocomon] 特性悬浮只列当前那一枚 宠={} 摘掉候选={} 行", RocoAbilityMap.slugOf(pokemon), lines.size() - blank);
                     }

                  }
               }
            }
         }
      }
   }

   private static boolean seen(Pokemon mon) {
      if (logged >= 12) {
         return false;
      } else if (!SEEN.add(RocoAbilityMap.slugOf(mon))) {
         return false;
      } else {
         ++logged;
         return true;
      }
   }
}
