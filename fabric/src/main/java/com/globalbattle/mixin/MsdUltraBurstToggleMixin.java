package com.globalbattle.mixin;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.github.yajatkaul.mega_showdown.gimmick.UltraGimmick;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.rules.MonRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({UltraGimmick.class})
public abstract class MsdUltraBurstToggleMixin {
   private static boolean globalbattle$logged;

   @Inject(
      method = {"ultraBurstToggle"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private static void globalbattle$block(Pokemon mon, CallbackInfo ci) {
      if (MonRules.usesRocoRules(mon)) {
         if (!globalbattle$logged) {
            globalbattle$logged = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 战斗外究极爆发已取消（ultraBurstToggle）");
         }

         ci.cancel();
      }
   }
}
