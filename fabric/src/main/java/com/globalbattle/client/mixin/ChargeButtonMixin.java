package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.client.gui.battle.subscreen.BattleMoveSelection;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.ChargeButton;
import com.globalbattle.rules.SystemSwitches;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"com.cobblemon.mod.common.client.gui.battle.subscreen.BattleMoveSelection"},
   remap = false
)
public abstract class ChargeButtonMixin {
   @Shadow(
      remap = false
   )
   private List<? extends BattleMoveSelection.MoveTile> moveTiles;
   @Unique
   private static int globalbattle$clickLog;

   @Inject(
      method = {"mousePrimaryClicked"},
      at = @At("HEAD"),
      cancellable = true,
      require = 0,
      remap = false
   )
   private void globalbattle$chargeClick(double mx, double my, CallbackInfoReturnable<Boolean> cir) {
      if (SystemSwitches.rocoBattleSystem()) {
         try {
            ChargeButton.Rect r = ChargeButton.anchor(this.moveTiles);
            if(com.globalbattle.client.EchoButton.click((BattleMoveSelection)(Object)this,r,mx,my)){cir.setReturnValue(true);return;}
            if(com.globalbattle.client.WishButton.click((BattleMoveSelection)(Object)this,r,mx,my)){cir.setReturnValue(true);return;}
            if (r == null || !r.hasCharge((int)mx, (int)my)) {
               return;
            }

            BattleMoveSelection.MoveTile tile = ChargeButton.chargeTile(this.moveTiles);
            boolean usable = ChargeButton.usable() && tile != null && tile.getSelectable();
            if (globalbattle$clickLog < 6) {
               ++globalbattle$clickLog;
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 聚能点击 鼠标=({},{}) 中心=({},{}) 可用={} 有格={}", new Object[]{(int)mx, (int)my, r.cx(), r.cy(), usable, tile != null});
            }

            cir.setReturnValue(true);
            if (usable) {
               tile.onClick();
            }
         } catch (Throwable t) {
            if (globalbattle$clickLog < 6) {
               ++globalbattle$clickLog;
               GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 聚能点击判定失败。", t);
            }
         }

      }
   }
}
