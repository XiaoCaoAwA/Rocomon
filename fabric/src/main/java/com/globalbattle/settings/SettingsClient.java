package com.globalbattle.settings;

import com.globalbattle.client.config.SystemsConfigScreen;
import com.mojang.blaze3d.platform.InputConstants.Type;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;

public final class SettingsClient implements ClientModInitializer {
   public static boolean pvpRoco;

   public void onInitializeClient() {
      KeyMapping var1 = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.rocomon.settings", Type.KEYSYM, 297, "category.rocomon"));
      ClientTickEvents.END_CLIENT_TICK.register((ClientTickEvents.EndTick)(var1x) -> {
         while(var1.consumeClick()) {
            var1x.setScreen(new SystemsConfigScreen(var1x.screen));
         }

      });
      ClientPlayNetworking.registerGlobalReceiver(ModeOffer.ID, (var0, var1x) -> var1x.client().execute(() -> var1x.client().setScreen(new ModeOfferScreen(var0))));
      ClientPlayNetworking.registerGlobalReceiver(WildRatesNetwork.State.ID, (payload, context) -> context.client().execute(() -> {
         if (context.client().screen instanceof SystemsConfigScreen settings) settings.receiveRates(payload);
      }));
      ClientPlayNetworking.registerGlobalReceiver(SettingsState.ID, (var0, var1x) -> var1x.client().execute(() -> {
            Screen var3 = var1x.client().screen;
            if (var3 instanceof SystemsConfigScreen var2) {
               var2.receive(var0);
            }

         }));
   }
}
