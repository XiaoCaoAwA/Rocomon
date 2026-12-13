package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.client.gui.pokedex.PokedexGUI;
import com.globalbattle.rules.SystemSwitches;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PokedexGUI.class)
public abstract class PokedexModeRefreshMixin {
   private boolean rocomon$lastMode;
   private boolean rocomon$initialized;

   @Inject(method = "tick", at = @At("HEAD"), remap = false, require = 0)
   private void rocomon$refreshNativeWidgets(CallbackInfo ci) {
      boolean mode = SystemSwitches.rocoBattleSystem();
      if (!rocomon$initialized) {
         rocomon$initialized = true;
         rocomon$lastMode = mode;
         return;
      }
      if (mode != rocomon$lastMode) {
         rocomon$lastMode = mode;
         PokedexGUI gui = (PokedexGUI)(Object)this;
         gui.updateFilters(true);
         gui.updateTabInfoElement();
      }
   }
}
