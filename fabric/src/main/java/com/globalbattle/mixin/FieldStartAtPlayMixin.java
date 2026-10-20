package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.interpreter.instructions.FieldStartInstruction;
import com.globalbattle.battle.FieldSync;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({FieldStartInstruction.class})
public abstract class FieldStartAtPlayMixin {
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
   private void globalbattle$fieldStartAtPlay(PokemonBattle battle, CallbackInfo ci) {
      FieldSync.observe(battle, this.message.getRawMessage());
   }
}
