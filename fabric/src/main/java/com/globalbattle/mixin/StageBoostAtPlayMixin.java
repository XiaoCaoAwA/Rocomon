package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.interpreter.instructions.BoostInstruction;
import com.globalbattle.battle.StageSync;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({BoostInstruction.class})
public abstract class StageBoostAtPlayMixin {
   @Shadow(
      remap = false
   )
   @Final
   private BattleMessage message;

   @Inject(
      method = {"invoke(Lcom/cobblemon/mod/common/api/battles/model/PokemonBattle;)V"},
      at = @At("TAIL"),
      remap = false,
      require = 0
   )
   private void globalbattle$stageBoostAtPlay(PokemonBattle battle, CallbackInfo ci) {
      StageSync.observe(battle, this.message.getRawMessage());
   }
}
