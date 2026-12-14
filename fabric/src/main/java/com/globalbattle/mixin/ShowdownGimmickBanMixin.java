package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.ShowdownActionRequest;
import com.cobblemon.mod.common.battles.ShowdownMoveset;
import com.cobblemon.mod.common.battles.ShowdownMoveset.Gimmick;
import com.globalbattle.settings.ModePolicy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ShowdownActionRequest.class})
public abstract class ShowdownGimmickBanMixin {
   @Inject(method = "sanitize", at = @At("RETURN"), remap = false, require = 1)
   private void globalbattle$banAllGimmicks(PokemonBattle battle, BattleActor actor, CallbackInfo ci) {
      // A mixed party is legal in Pokemon mode. Its bench must never change the active moveset.
      if (battle == null || battle.getFormat() == null || !ModePolicy.roco(battle.getFormat())) return;
      var active = ((ShowdownActionRequest)(Object)this).getActive();
      if (active == null) return;
      for (ShowdownMoveset moves : active) {
         if (moves == null) continue;
         moves.blockGimmick(Gimmick.MEGA_EVOLUTION);
         moves.blockGimmick(Gimmick.ULTRA_BURST);
         moves.blockGimmick(Gimmick.Z_POWER);
         moves.blockGimmick(Gimmick.DYNAMAX);
         moves.blockGimmick(Gimmick.TERASTALLIZATION);
         moves.setMaxMoves(null);
         moves.setCanZMove(null);
      }
   }
}
