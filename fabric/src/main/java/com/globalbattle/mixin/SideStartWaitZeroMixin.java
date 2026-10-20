package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.cobblemon.mod.common.battles.interpreter.instructions.SideStartInstruction;
import com.globalbattle.battle.MarkSideWait;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({SideStartInstruction.class})
public abstract class SideStartWaitZeroMixin {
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
   private float globalbattle$markSideStartDoesNotStall(float seconds) {
      return MarkSideWait.secondsFor(this.message, seconds);
   }
}
