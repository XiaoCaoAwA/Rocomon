package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.client.gui.summary.widgets.screens.info.InfoWidget;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.client.SummaryModeDataAdapter;
import com.globalbattle.rules.ModeProfileResolver.Profile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InfoWidget.class)
public abstract class SummaryInfoWidgetModeMixin {
   @Shadow private Pokemon pokemon;
   @Shadow protected int x;
   @Shadow protected int y;

   @Inject(method = "method_48579", at = @At("TAIL"), remap = false, require = 0)
   private void rocomon$modeInfo(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      Profile profile = SummaryModeDataAdapter.profile(pokemon);
      if (profile == null) return;
      var font = Minecraft.getInstance().font;
      int color = profile.mode().name().equals("ROCO") ? 0xFFFFC52E : 0xFF6EC2E2;
      graphics.drawString(font, Component.literal(profile.mode().name().equals("ROCO") ? "洛克模式" : "宝可梦模式"), x + 220, y + 8, color, true);
      graphics.drawString(font, Component.literal("属性: " + String.join(" / ", profile.types())), x + 220, y + 28, 0xFFFFFFFF, false);
      graphics.drawString(font, Component.literal("能力: " + profile.abilities().stream().map(id -> com.globalbattle.client.ModeEffectsClient.label("abilities", id, "name", Component.translatable("cobblemon.ability." + id).getString())).collect(java.util.stream.Collectors.joining(" / "))), x + 220, y + 44, 0xFFFFFFFF, false);
   }
}

