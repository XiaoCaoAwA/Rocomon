package com.globalbattle.client.config;

import net.minecraft.client.gui.screens.Screen;

public final class YaclSystemsScreen {
   private YaclSystemsScreen() {
   }

   public static boolean available() {
      return false;
   }

   public static Screen create(Screen var0) {
      return new SystemsConfigScreen(var0);
   }
}
