package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.moves.Move;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.RocoClassBadge;
import com.globalbattle.client.RocoCost;
import com.globalbattle.client.RocoCostBadge;
import com.globalbattle.rules.SystemSwitches;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"com.cobblemon.mod.common.client.gui.summary.widgets.screens.moves.MoveSlotWidget"},
   remap = false
)
public abstract class MoveSlotEnergyCostMixin {
   @Shadow(
      remap = false
   )
   private Move move;
   private static int globalbattle$slotLog;
   private static int globalbattle$starLog;

   @Inject(
      method = {"method_48579"},
      at = @At("HEAD"),
      require = 0,
      remap = false
   )
   private void globalbattle$ownerForTooltip(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      RocoClassBadge.stashTooltipOwner(this.move == null ? null : this.move.getTemplate());
   }

   @Inject(
      method = {"method_48579"},
      at = @At("TAIL"),
      require = 0,
      remap = false
   )
   private void globalbattle$costStar(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (SystemSwitches.rocoBattleSystem()) {
         if (this.move != null) {
            int cost = RocoCost.of(this.move);
            if (cost > 0) {
               AbstractWidget self = (AbstractWidget)(Object)this;
               int cx = self.getX() + 86;
               int cy = self.getY() + 16;
               RocoCostBadge.drawStar(context, cx, cy);
               if (globalbattle$starLog < 3) {
                  ++globalbattle$starLog;
                  GlobalBattleCoreMod.LOGGER.info("[Rocomon] 详情页星星 格=({},{}) 星心=({},{}) 能耗={}", new Object[]{self.getX(), self.getY(), cx, cy, cost});
               }

            }
         }
      }
   }

   @ModifyArg(
      method = {"method_48579"},
      require = 0,
      remap = false,
      index = 0,
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_2561;method_43470(Ljava/lang/String;)Lnet/minecraft/class_5250;"
)
   )
   private String globalbattle$cost(String shown) {
      if (!SystemSwitches.rocoBattleSystem()) {
         return shown;
      } else {
         int cost = RocoCost.of(this.move);
         if (globalbattle$slotLog < 3) {
            ++globalbattle$slotLog;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 详情页能耗 招式={} 原生写的={} 能耗={}", new Object[]{this.move == null ? "null" : this.move.getName(), shown, cost});
         }

         return cost == 0 ? "" : String.valueOf(cost);
      }
   }
}
