package com.globalbattle.inject.settings;

import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.battles.BattleSide;
import com.cobblemon.mod.common.battles.BattleStartResult;
import com.globalbattle.settings.BattleSelection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {BattleRegistry.class},
   remap = false
)
public abstract class BattleSelectionMixin {
   @Inject(
      method = {"startBattle"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void rocomon$select(BattleFormat var0, BattleSide var1, BattleSide var2, boolean var3, CallbackInfoReturnable<BattleStartResult> var4) {
      if (!BattleSelection.bypass()) {
         var4.setReturnValue(BattleSelection.select(var0, var1, var2, var3));
      }

   }
}
