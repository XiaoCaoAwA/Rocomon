package com.globalbattle.data;

import com.globalbattle.GlobalBattleCoreMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

public class RocoScriptsInit implements ModInitializer, ClientModInitializer {
   public void onInitialize() {
      ServerTickEvents.END_SERVER_TICK.register((ServerTickEvents.EndTick)(server) -> RocoScripts.refresh(server.getResourceManager()));
      GlobalBattleCoreMod.LOGGER.info("[Rocomon] 脚本索引接线已挂（服务端 tick）。");
   }

   public void onInitializeClient() {
      ClientTickEvents.END_CLIENT_TICK.register((ClientTickEvents.EndTick)(client) -> {
         MinecraftServer server = client.getSingleplayerServer();
         if (server != null) {
            RocoScripts.refresh(server.getResourceManager());
         }

      });
      GlobalBattleCoreMod.LOGGER.info("[Rocomon] 脚本索引接线已挂（客户端 tick，读整合服的 data 侧）。");
   }
}
