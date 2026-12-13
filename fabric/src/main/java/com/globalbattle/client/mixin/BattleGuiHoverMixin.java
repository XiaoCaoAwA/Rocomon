package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.battles.InBattleMove;
import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.client.battle.ClientBattle;
import com.cobblemon.mod.common.client.battle.SingleActionRequest;
import com.cobblemon.mod.common.client.gui.battle.BattleGUI;
import com.cobblemon.mod.common.client.gui.battle.subscreen.BattleActionSelection;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.MarkHover;
import com.globalbattle.rules.SystemSwitches;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({BattleGUI.class})
public abstract class BattleGuiHoverMixin {
   private static int globalbattle$guiProbe;
   private static boolean globalbattle$hoverFailed;
   private static int globalbattle$actionProbe;
   private static ClientBattle globalbattle$actionSeen;

   private void globalbattle$probeAction() {
      ClientBattle battle = CobblemonClient.INSTANCE.getBattle();
      if (battle != null) {
         if (battle != globalbattle$actionSeen) {
            globalbattle$actionSeen = battle;
            globalbattle$actionProbe = 0;
         }

         if (globalbattle$actionProbe < 3) {
            ++globalbattle$actionProbe;
            BattleActionSelection sel = ((BattleGUI)(Object)this).getCurrentActionSelection();
            SingleActionRequest req = battle.getFirstUnansweredRequest();
            StringBuilder moves = new StringBuilder();
            if (req != null && req.getMoveSet() != null && req.getMoveSet().getMoves() != null) {
               for(InBattleMove m : req.getMoveSet().getMoves()) {
                  if (m == null) {
                     moves.append("<null条目> ");
                  } else {
                     moves.append(m.getId()).append('/').append(m.getMove()).append("(pp=").append(m.getPp()).append('/').append(m.getMaxpp()).append(") ");
                  }
               }
            }

            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 行动盘探针 选择={} 请求={} 强制换人={} 可取消={} 招式表=[{}]", new Object[]{sel == null ? "null（所以按键不画）" : sel.getClass().getSimpleName(), req == null ? "无" : String.valueOf(req.getActivePokemon() == null ? "?" : req.getActivePokemon().getPNX()), req == null ? "-" : req.getForceSwitch(), req == null ? "-" : req.getCanCancel(), moves});
         }
      }
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = @At("TAIL")
   )
   private void globalbattle$drawHover(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (CobblemonClient.INSTANCE.getBattle() != null) {
         if (!globalbattle$hoverFailed) {
            try {
               try {
                  this.globalbattle$probeAction();
               } catch (Throwable var7) {
                  globalbattle$actionProbe = 3;
               }

               MarkHover.pick(mouseX, mouseY);
               MarkHover.render(context, mouseX, mouseY);
               if (globalbattle$guiProbe < 4) {
                  ++globalbattle$guiProbe;
                  Minecraft mc = Minecraft.getInstance();
                  GlobalBattleCoreMod.LOGGER.info("[Rocomon] 悬停探针 接缝=gui 格子={} 鼠标=({},{}) 命中={} 屏幕={}x{}", new Object[]{MarkHover.chips().size(), mouseX, mouseY, MarkHover.hoveredId(), mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight()});
               }
            } catch (Throwable t) {
               globalbattle$hoverFailed = true;
               GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 印记说明悬浮层失败,本局不再尝试。", t);
            }

         }
      }
   }
}

