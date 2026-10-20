package com.globalbattle.mixin;

import com.cobblemon.mod.common.battles.InBattleGimmickMove;
import com.cobblemon.mod.common.battles.InBattleMove;
import com.cobblemon.mod.common.battles.ShowdownMoveset;
import com.globalbattle.GlobalBattleCoreMod;
import java.util.List;
import kotlin.Unit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ShowdownMoveset.class})
public abstract class ShowdownMovesetGimmickZipMixin {
   private static boolean globalbattle$logged;

   @Inject(
      method = {"setGimmickMapping()Lkotlin/Unit;"},
      at = @At("HEAD"),
      cancellable = true,
      require = 0,
      remap = false
   )
   private void globalbattle$zipWithinBounds(CallbackInfoReturnable<Unit> cir) {
      ShowdownMoveset self = (ShowdownMoveset)(Object)this;
      List<InBattleGimmickMove> gimmick = self.getCanZMove() != null ? self.getCanZMove() : self.getMaxMoves();
      List<InBattleMove> moves = self.getMoves();
      if (gimmick != null && moves != null && moves.size() > gimmick.size()) {
         for(int i = 0; i < moves.size(); ++i) {
            InBattleMove move = (InBattleMove)moves.get(i);
            if (move != null) {
               move.setGimmickMove(i < gimmick.size() ? (InBattleGimmickMove)gimmick.get(i) : null);
            }
         }

         if (!globalbattle$logged) {
            globalbattle$logged = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 招式表夹界 招式表={} 格 变身表={} 格，后 {} 格没有变身招按空处理（原生在这里会抛 IndexOutOfBoundsException，整条 |request| 就废了）", new Object[]{moves.size(), gimmick.size(), moves.size() - gimmick.size()});
         }

         cir.setReturnValue(Unit.INSTANCE);
      }
   }
}
