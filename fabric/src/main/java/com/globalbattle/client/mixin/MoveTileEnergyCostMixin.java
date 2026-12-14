package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.moves.Moves;
import com.cobblemon.mod.common.battles.InBattleMove;
import com.cobblemon.mod.common.client.gui.battle.subscreen.BattleMoveSelection;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.ChargeButton;
import com.globalbattle.client.EnergyClientState;
import com.globalbattle.client.RocoCost;
import com.globalbattle.client.RocoCostBadge;
import com.globalbattle.client.WishButton;
import com.globalbattle.rules.SystemSwitches;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"com.cobblemon.mod.common.client.gui.battle.subscreen.BattleMoveSelection$MoveTile"},
   remap = false
)
public abstract class MoveTileEnergyCostMixin {
   // MoveTile caches the badge type and background tint in its constructor.
   // Resolve Impact before that happens for both preview and server-confirmed tiles.
   @Redirect(method = "<init>", at = @At(value = "INVOKE",
         target = "Lcom/cobblemon/mod/common/api/moves/Moves;getByNameOrDummy(Ljava/lang/String;)Lcom/cobblemon/mod/common/api/moves/MoveTemplate;"),
         require = 1, remap = false)
   private MoveTemplate rocomon$wishTemplate(String id) {
      return WishButton.tileTemplate(this.moveSelection.getRequest(), Moves.getByNameOrDummy(id));
   }

   // The fifth native rectangle overlaps the third tile. Only the separate
   // Charge button may submit this action.
   @Inject(method = "isHovered(DD)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void globalbattle$hideChargeHitbox(double x, double y, CallbackInfoReturnable<Boolean> cir) {
      if (SystemSwitches.rocoBattleSystem() && ChargeButton.isCharge(this.move)) cir.setReturnValue(false);
   }

   @Shadow(
      remap = false
   )
   private InBattleMove move;
   @Shadow(
      remap = false
   )
   private BattleMoveSelection moveSelection;
   @Shadow(
      remap = false
   )
   private float x;
   @Shadow(
      remap = false
   )
   private float y;
   @Unique
   private static final Set<String> globalbattle$tileSeen = Collections.synchronizedSet(new LinkedHashSet());
   @Unique
   private static int globalbattle$badgeLog;
   @Unique
   private static int globalbattle$chargeLog;

   @ModifyArg(
      method = {"render"},
      require = 0,
      remap = false,
      index = 0,
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_2561;method_43470(Ljava/lang/String;)Lnet/minecraft/class_5250;"
)
   )
   private String globalbattle$costLabel(String shown) {
      return this.globalbattle$label(shown);
   }

   @ModifyArg(
      method = {"render"},
      require = 0,
      remap = false,
      index = 0,
      at = @At(
   value = "INVOKE",
   target = "Lcom/cobblemon/mod/common/api/text/TextKt;text(Ljava/lang/String;)Lnet/minecraft/class_5250;"
)
   )
   private String globalbattle$costLabelSentinel(String shown) {
      return this.globalbattle$label(shown);
   }

   @Unique
   private String globalbattle$label(String shown) {
      if (!SystemSwitches.rocoBattleSystem()) {
         return shown;
      } else {
         String id = this.move == null ? null : this.move.getId();
         int table = EnergyClientState.cost(this.moveSelection.getRequest(), this.move);
         int cost = this.globalbattle$resolvedCost();
         if (id != null && globalbattle$tileSeen.size() < 12 && globalbattle$tileSeen.add(id)) {
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 技能格能耗 招式={} 原生写的={} 能耗={} 来源={} 槽位={} 我方能量={} 表里={}", new Object[]{id, shown, cost, table >= 0 ? "服务端表" : "本地兜底", EnergyClientState.ourSlot(), EnergyClientState.ours().energy(), EnergyClientState.costKeysForOurSlot()});
         }

         return cost < 0 ? shown : "";
      }
   }

   @Unique
   private int globalbattle$resolvedCost() {
      String id = this.move == null ? null : this.move.getId();
      int got = EnergyClientState.cost(this.moveSelection.getRequest(), this.move);
      if (got < 0 && "yuanlichongji".equals(id)) return 2;
      if (got >= 0) {
         return got;
      } else if (id == null) {
         return -1;
      } else {
         MoveTemplate t = Moves.getByName(id);
         return t == null ? -1 : RocoCost.ofTemplate(t);
      }
   }

   @Inject(
      method = {"render"},
      at = @At("TAIL"),
      require = 0,
      remap = false
   )
   private void globalbattle$costBadge(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (SystemSwitches.rocoBattleSystem()) {
         com.globalbattle.client.MoveDetailsClient.badge(context, (BattleMoveSelection.MoveTile)(Object)this, mouseX, mouseY);
         int cost = this.globalbattle$resolvedCost();
         if (cost >= 0) {
            RocoCostBadge.draw(context, (int)this.x, (int)this.y, cost);
            if (globalbattle$badgeLog < 4) {
               ++globalbattle$badgeLog;
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 能耗石 格=({},{}) 石心=({},{}) 半径={} 能耗={} 色={}", new Object[]{(int)this.x, (int)this.y, (int)this.x + 81, (int)this.y + 16, 6, cost, Integer.toHexString(RocoCostBadge.colorFor(cost))});
            }

         }
      }
   }

   @Inject(
      method = {"render"},
      at = @At("HEAD"),
      cancellable = true,
      require = 0,
      remap = false
   )
   private void globalbattle$chargeDisc(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (ChargeButton.isCharge(this.move)) {
         ci.cancel();
         if (SystemSwitches.rocoBattleSystem()) {
            try {
               ChargeButton.Rect r = ChargeButton.anchor(this.moveSelection.getMoveTiles());
               if (r == null) {
                  return;
               }

               boolean hovered = r.hasCharge(mouseX, mouseY);
               boolean enabled = ChargeButton.chargeTile(this.moveSelection.getMoveTiles()).getSelectable();
               ChargeButton.draw(context, r, hovered, enabled);
               com.globalbattle.client.WishButton.draw(context,r,mouseX,mouseY);
               com.globalbattle.client.EchoButton.draw(context,this.moveSelection,r,mouseX,mouseY);
               if (globalbattle$chargeLog < 3) {
                  ++globalbattle$chargeLog;
                  EnergyClientState.Snap e = EnergyClientState.ours();
                  GlobalBattleCoreMod.LOGGER.info("[Rocomon] 聚能钮 中心=({},{}) 边长={} 悬停={} 可用={} 我方能量={}/{}", new Object[]{r.cx(), r.cy(), ChargeButton.SIZE, hovered, enabled, e.energy(), e.max()});
               }
            } catch (Throwable t) {
               if (globalbattle$chargeLog < 3) {
                  ++globalbattle$chargeLog;
                  GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 聚能钮画不出来，这一屏只能靠键盘出招。", t);
               }
            }

         }
      }
   }
}
