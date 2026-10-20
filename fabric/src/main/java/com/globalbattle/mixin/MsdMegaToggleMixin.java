package com.globalbattle.mixin;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.github.yajatkaul.mega_showdown.gimmick.MegaGimmick;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.rules.MonRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MegaGimmick.class})
public abstract class MsdMegaToggleMixin {
   private static boolean globalbattle$logged;

   @Inject(
      method = {"megaToggle"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private static void globalbattle$block(Pokemon mon, CallbackInfo ci) {
      if (MonRules.usesRocoRules(mon)) {
         if (!globalbattle$logged) {
            globalbattle$logged = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 战斗外超级进化已拦下（megaToggle 被取消）");
         }

         ci.cancel();
      }
   }
}
