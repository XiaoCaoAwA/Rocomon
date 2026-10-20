package com.globalbattle.client.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screens.Screen;

public final class GlobalBattleModMenu implements ModMenuApi {
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      return (parent) -> (Screen)(YaclSystemsScreen.available() ? YaclSystemsScreen.create(parent) : new SystemsConfigScreen(parent));
   }
}
