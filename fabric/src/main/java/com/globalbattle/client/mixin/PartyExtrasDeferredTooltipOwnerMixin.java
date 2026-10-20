package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.globalbattle.client.RocoClassBadge;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"party.extras.cobblemon.client.tooltip.MoveTooltipHelper"}
)
public class PartyExtrasDeferredTooltipOwnerMixin {
   @Shadow(
      remap = false
   )
   private static MoveTemplate hoveredMove;

   @Inject(
      remap = false,
      require = 0,
      method = {"renderDeferredTooltip(Lnet/minecraft/class_332;)V"},
      at = @At("HEAD")
   )
   private static void rocomon$stashOwner(GuiGraphics ctx, CallbackInfo ci) {
      RocoClassBadge.stashTooltipOwner(hoveredMove);
   }
}
