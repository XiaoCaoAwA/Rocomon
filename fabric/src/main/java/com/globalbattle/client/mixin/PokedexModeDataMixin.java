package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.pokedex.entry.PokedexEntry;
import com.cobblemon.mod.common.client.gui.pokedex.PokedexGUI;
import com.globalbattle.rules.ModeProfileResolver;
import com.globalbattle.rules.ModeProfileResolver.Mode;
import com.globalbattle.rules.ModeProfileResolver.Profile;
import com.globalbattle.rules.SystemSwitches;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PokedexGUI.class)
public abstract class PokedexModeDataMixin {
   @Shadow private PokedexEntry selectedEntry;
   @Shadow protected int width;
   private static boolean rocomon$pokedexRoco;

   @Inject(method = "init", at = @At("TAIL"), remap = false, require = 0)
   private void rocomon$initMode(CallbackInfo ci) {
      rocomon$pokedexRoco = com.globalbattle.client.SummaryModeDataAdapter.mode() == Mode.ROCO;
   }

   @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
   private void rocomon$toggleMode(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
      PokedexGUI self = (PokedexGUI)(Object)this;
      int x = width - 190;
      if (button == 0 && mouseX >= x && mouseX <= x + 175 && mouseY >= 8 && mouseY <= 30) {
         rocomon$pokedexRoco = !rocomon$pokedexRoco;
         com.globalbattle.client.SummaryModeDataAdapter.setViewedMode(rocomon$pokedexRoco ? Mode.ROCO : Mode.POKEMON);
         self.updateTabInfoElement();
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "render", at = @At("TAIL"), remap = false, require = 0)
   private void rocomon$renderModeData(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      int x = width - 190;
      Mode mode = rocomon$pokedexRoco ? Mode.ROCO : Mode.POKEMON;
      com.globalbattle.client.SummaryModeDataAdapter.setViewedMode(mode);
      graphics.fill(x, 8, x + 175, 30, rocomon$pokedexRoco ? 0xFFB47B18 : 0xFF277EA8);
      graphics.drawString(Minecraft.getInstance().font,
          Component.literal(rocomon$pokedexRoco ? "洛克模式（点击切换）" : "宝可梦模式（点击切换）"), x + 8, 15, 0xFFFFFFFF, true);
      if (selectedEntry == null) return;
      String species = selectedEntry.getSpeciesId().getPath();
      Profile profile = ModeProfileResolver.get(species, mode);
      if (profile == null) return;
      graphics.drawString(Minecraft.getInstance().font, Component.literal("属性: " + String.join(" / ", profile.types())), x - 220, 38, 0xFFFFFFFF, false);
      graphics.drawString(Minecraft.getInstance().font, Component.literal("特性: " + profile.abilities().stream().map(id -> com.globalbattle.client.ModeEffectsClient.label("abilities", id, "name", Component.translatable("cobblemon.ability." + id).getString())).collect(java.util.stream.Collectors.joining(" / "))), x - 220, 52, 0xFFFFFFFF, false);
      String abilityDesc = profile.abilities().stream().map(id -> com.globalbattle.client.ModeEffectsClient.label("abilities", id, "description", Component.translatable("cobblemon.ability." + id + ".desc").getString())).collect(java.util.stream.Collectors.joining(" / "));
      graphics.drawString(Minecraft.getInstance().font, Component.literal(abilityDesc), x - 220, 66, 0xFFFFFFFF, false);
      graphics.drawString(Minecraft.getInstance().font, Component.literal("种族值: " + profile.stats()), x - 220, 80, 0xFFFFFFFF, false);
      String moves = profile.moves().stream().map(id -> com.globalbattle.client.ModeEffectsClient.label("moves", id, "name", Component.translatable("cobblemon.move." + id).getString())).reduce((a,b) -> a + ", " + b).orElse("");
      graphics.drawString(Minecraft.getInstance().font, Component.literal("技能: " + moves), x - 220, 94, 0xFFFFFFFF, false);
   }
}



