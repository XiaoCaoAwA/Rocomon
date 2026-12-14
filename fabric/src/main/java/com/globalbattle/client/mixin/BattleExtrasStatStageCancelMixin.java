package com.globalbattle.client.mixin;

import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.RocoBattleUiState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"name.modid.client.StatStageRenderer"}
)
public abstract class BattleExtrasStatStageCancelMixin {
   private static boolean globalbattle$loggedOnce;
   private static boolean globalbattle$loggedOff;

   @Inject(
      method = {"render"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void globalbattle$hideBattleExtrasStatStage(CallbackInfo ci) {
      if (!RocoBattleUiState.rocoBattle()) {
         if (!globalbattle$loggedOff) {
            globalbattle$loggedOff = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克玩法闸=关 battle-extras 增减益栏交回原生");
         }

      } else {
         if (!globalbattle$loggedOnce) {
            globalbattle$loggedOnce = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] battle-extras 增减益栏已屏蔽，洛克段位由属性段位印记行显示");
         }

         ci.cancel();
      }
   }
}
