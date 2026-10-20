package com.globalbattle.mixin;

import com.github.yajatkaul.mega_showdown.config.MegaShowdownConfig;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.rules.SystemSwitches;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MegaShowdownConfig.class})
public abstract class MegaShowdownConfigForceOffMixin {
   private static boolean globalbattle$logged;

   @Inject(
      method = {"load"},
      at = @At("TAIL"),
      remap = false,
      require = 0
   )
   private static void globalbattle$pinOff(CallbackInfo ci) {
      if (!SystemSwitches.rocoBattleSystem()) {
         if (!globalbattle$logged) {
            globalbattle$logged = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克玩法闸=关 变身那六个值交回玩家自己的 mega_showdown config（这颗挂在 MSD 的 load 上，改设置要重启或 /reload 才生效）");
         }

      } else {
         MegaShowdownConfig.mega = false;
         MegaShowdownConfig.zMoves = false;
         MegaShowdownConfig.terastallization = false;
         MegaShowdownConfig.dynamax = false;
         MegaShowdownConfig.outSideMega = false;
         MegaShowdownConfig.outSideUltraBurst = false;
         if (!globalbattle$logged) {
            globalbattle$logged = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] MSD 变身四系统已在配置层钉死（mega/zMoves/terastallization/dynamax/outSideMega/outSideUltraBurst 全 false，盘上文件未改）");
         }

      }
   }
}
