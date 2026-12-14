package com.globalbattle.client.mixin;

import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.BattleHudLayout;
import net.minecraft.client.gui.GuiGraphics;
import com.globalbattle.client.RocoBattleUiState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"name.modid.client.OpponentInfoSideRenderer"}
)
public abstract class BattleExtrasAtlasWidthOpponentInfoSideMixin {
   private static boolean logged;
   private static boolean gimmickLogged;

   @Inject(method = "renderStripShell(Lnet/minecraft/class_332;IIIIIZ)V", at = @At("HEAD"), require = 0, remap = false)
   private static void rocomon$reportStrip(GuiGraphics gui, int x, int y, int width, int height, int count, boolean horizontal, CallbackInfo ci) {
      BattleHudLayout.report(false, x, y, width, height);
   }

   @ModifyConstant(
      method = {"renderSmallTypeIcon(Lnet/minecraft/class_332;IILjava/lang/String;FFI)V"},
      constant = {@Constant(
   intValue = 648
)},
      remap = false,
      require = 0
   )
   private static int rocomon$sheetWidth(int v) {
      if (!logged) {
         logged = true;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] battle-extras 图集宽已抬到 1296 宿主=OpponentInfoSideRenderer");
      }

      return 1296;
   }

   @Inject(
      method = {"renderGimmickUsagePanel(Lnet/minecraft/class_332;IIIIZ)V"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private static void rocomon$hideGimmickPanel(CallbackInfo ci) {
      if (RocoBattleUiState.rocoBattle()) {
         ci.cancel();
         if (!gimmickLogged) {
            gimmickLogged = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 待机 HUD 右侧那簇变身钮已摘（宿主=OpponentInfoSideRenderer，洛克玩法开着）");
         }

      }
   }
}
