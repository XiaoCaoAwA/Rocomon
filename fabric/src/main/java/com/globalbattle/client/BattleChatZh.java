package com.globalbattle.client;

import com.globalbattle.GlobalBattleCoreMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class BattleChatZh implements ClientModInitializer {
   static final String FATAL = "A fatal error occurred. Please report to developers.";
   static final String KEY = "rocomon.battle.fatal";
   private static boolean registered;
   private static int logged;

   public void onInitializeClient() {
      register();
   }

   public static synchronized void register() {
      if (!registered) {
         registered = true;
         ClientReceiveMessageEvents.ALLOW_GAME.register((ClientReceiveMessageEvents.AllowGame)(message, overlay) -> {
            if (message == null) {
               return true;
            } else if (!"A fatal error occurred. Please report to developers.".equals(message.getString())) {
               return true;
            } else {
               MutableComponent zh = Component.translatable("rocomon.battle.fatal");
               zh.setStyle(zh.getStyle().applyFormat(ChatFormatting.RED));
               Minecraft.getInstance().gui.getChat().addMessage(zh);
               if (logged++ < 3) {
                  GlobalBattleCoreMod.LOGGER.info("[Rocomon] 战斗兜底红字已换成中文（键 {}，原文案已不再显示）。", "rocomon.battle.fatal");
               }

               return false;
            }
         });
      }
   }
}
