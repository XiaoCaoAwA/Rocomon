package com.globalbattle.client.mixin;

import com.github.yajatkaul.mega_showdown.client.battle.hud.StatChangeRenderer;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.RocoBattleUiState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({StatChangeRenderer.class})
public abstract class StatChangeRendererCancelMixin {
   private static boolean globalbattle$loggedOnce;
   private static boolean globalbattle$loggedOff;

   @Inject(
      method = {"render"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void globalbattle$hideTextStatBadges(CallbackInfo ci) {
      if (!RocoBattleUiState.rocoBattle()) {
         if (!globalbattle$loggedOff) {
            globalbattle$loggedOff = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克玩法闸=关 MSD 文字属性徽章交回原生");
         }

      } else {
         if (!globalbattle$loggedOnce) {
            globalbattle$loggedOnce = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] MSD 文字属性徽章已屏蔽，改由属性段位印记行显示");
         }

         ci.cancel();
      }
   }
}
