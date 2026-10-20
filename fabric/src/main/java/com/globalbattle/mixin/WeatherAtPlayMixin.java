package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.interpreter.instructions.WeatherInstruction;
import com.globalbattle.battle.FieldSync;
import com.globalbattle.battle.WeatherUpkeepWait;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({WeatherInstruction.class})
public abstract class WeatherAtPlayMixin {
   @Shadow(
      remap = false
   )
   @Final
   private BattleMessage message;

   @ModifyArg(
      method = {"invoke"},
      at = @At(
   value = "INVOKE",
   remap = false,
   target = "Lcom/cobblemon/mod/common/api/battles/model/PokemonBattle;dispatchWaiting(FLkotlin/jvm/functions/Function0;)V"
),
      index = 0,
      remap = false,
      require = 0
   )
   private float globalbattle$weatherUpkeepDoesNotStall(float seconds) {
      return WeatherUpkeepWait.secondsFor(this.message, seconds);
   }

   @Inject(
      method = {"invoke(Lcom/cobblemon/mod/common/api/battles/model/PokemonBattle;)V"},
      at = @At("TAIL"),
      remap = false,
      require = 0
   )
   private void globalbattle$fieldWeatherAtPlay(PokemonBattle battle, CallbackInfo ci) {
      FieldSync.observe(battle, this.message.getRawMessage());
   }
}
