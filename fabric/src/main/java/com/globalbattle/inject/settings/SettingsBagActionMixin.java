package com.globalbattle.inject.settings;

import com.cobblemon.mod.common.battles.ActiveBattlePokemon;
import com.cobblemon.mod.common.battles.BagItemActionResponse;
import com.cobblemon.mod.common.battles.ShowdownMoveset;
import com.globalbattle.settings.BattleSystemAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {BagItemActionResponse.class},
   remap = false
)
public abstract class SettingsBagActionMixin {
   @Inject(
      method = {"isValid"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void rocomon$mode(ActiveBattlePokemon var1, ShowdownMoveset var2, boolean var3, CallbackInfoReturnable<Boolean> var4) {
      if (BattleSystemAccess.enabled(var1.getBattle())) {
         var4.setReturnValue(false);
      }

   }
}
