package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.client.gui.summary.Summary;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.client.SummaryModeDataAdapter;
import com.globalbattle.rules.ModeProfileResolver.Profile;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Summary.class)
public abstract class SummaryModeDataMixin {
   @Shadow public abstract Pokemon getSelectedPokemon$common();

   @Inject(method = "render", at = @At("TAIL"), remap = false, require = 0)
   private void rocomon$renderModeData(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      Pokemon pokemon = getSelectedPokemon$common();
      Profile profile = SummaryModeDataAdapter.profile(pokemon);
      if (profile == null) return;
      int color = profile.mode().name().equals("ROCO") ? 0xFFFFC52E : 0xFF6EC2E2;
      int x = graphics.guiWidth() / 2 + 40;
      int y = graphics.guiHeight() / 2 - 130;
      var font = net.minecraft.client.Minecraft.getInstance().font;
      graphics.drawString(font, Component.literal(profile.mode().name().equals("ROCO") ? "洛克模式" : "宝可梦模式"), x, y, color, true);
      graphics.drawString(font, Component.literal("属性: " + String.join(" / ", SummaryModeDataAdapter.types(pokemon))), x, y + 24, 0xFFFFFFFF, false);
      graphics.drawString(font, Component.literal("能力: " + SummaryModeDataAdapter.abilities(pokemon).stream().map(id -> com.globalbattle.client.ModeEffectsClient.label("abilities", id, "name", Component.translatable("cobblemon.ability." + id).getString())).collect(java.util.stream.Collectors.joining(" / "))), x, y + 42, 0xFFFFFFFF, false);
      graphics.drawString(font, Component.literal("种族值: " + profile.stats()), x, y + 60, 0xFFFFFFFF, false);
      graphics.drawString(font, Component.literal("技能: " + SummaryModeDataAdapter.moves(pokemon).stream().map(id -> com.globalbattle.client.ModeEffectsClient.label("moves", id, "name", Component.translatable("cobblemon.move." + id).getString())).collect(java.util.stream.Collectors.joining(", "))), x, y + 78, 0xFFFFFFFF, false);
      String desc=SummaryModeDataAdapter.abilities(pokemon).stream().map(id -> com.globalbattle.client.ModeEffectsClient.label("abilities",id,"description",Component.translatable("cobblemon.ability."+id+".desc").getString())).collect(java.util.stream.Collectors.joining(" / "));
      graphics.drawString(font,Component.literal(desc),x,y+96,0xFFFFFFFF,false);
   }
}


