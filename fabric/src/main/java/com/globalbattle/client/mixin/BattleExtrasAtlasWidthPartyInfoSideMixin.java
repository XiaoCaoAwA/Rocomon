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
   targets = {"name.modid.client.PartyInfoSideRenderer"}
)
public abstract class BattleExtrasAtlasWidthPartyInfoSideMixin {
   private static boolean logged;
   private static boolean gimmickLogged;

   @Inject(method = "renderStripShell(Lnet/minecraft/class_332;IIIIIZ)V", at = @At("HEAD"), require = 0, remap = false)
   private static void rocomon$reportStrip(GuiGraphics gui, int x, int y, int width, int height, int count, boolean horizontal, CallbackInfo ci) {
      BattleHudLayout.report(true, x, y, width, height);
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
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] battle-extras 图集宽已抬到 1296 宿主=PartyInfoSideRenderer");
      }

      return 1296;
   }

   @Inject(
      method = {"renderGimmickUsagePanel(Lnet/minecraft/class_332;IIIIZZ)V"},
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
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 待机 HUD 左侧那簇变身钮已摘（宿主=PartyInfoSideRenderer，洛克玩法开着；这一簇没有命中判定，所以只 cancel 绘制就是全摘）");
         }

      }
   }
}
