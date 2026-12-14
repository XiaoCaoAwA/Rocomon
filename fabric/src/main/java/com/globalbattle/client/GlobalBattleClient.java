package com.globalbattle.client;

import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.ArcaneCauldronBlock;
import com.globalbattle.client.chroma.CaptureBurst;
import com.globalbattle.client.chroma.ChromaTexture;
import com.globalbattle.client.chroma.ChromaUv;
import com.globalbattle.net.ChromaUvSync;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import com.globalbattle.marks.MarkCatalog;
import com.globalbattle.net.BattleMarksS2CPayload;
import com.globalbattle.net.CaptureBurstS2C;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class GlobalBattleClient implements ClientModInitializer {
   private static int receivedLog;

   public void onInitializeClient() {
      CauldronStirrerRenderer.register();
      GuluBallTooltip.register();
      CaptureBurst.init();
      WishImpactParticles.init();
      ClientPlayNetworking.registerGlobalReceiver(ChromaUvSync.ID, (packet, context) -> ChromaUv.install(packet.rules()));
      ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
         if (client.getConnection() == null || client.getConnection() == handler) ChromaUv.reset();
      }));
      ClientPlayNetworking.registerGlobalReceiver(ArcaneCauldronBlock.Open.ID, (packet, context) -> {
         var client = context.client();
         var player = context.player();
         client.execute(() -> {
            if (client.level == null || client.player != player || client.screen != null
                  || !client.level.dimension().location().equals(packet.dimension())
                  || !player.isAlive() || player.isSpectator() || !player.canInteractWithBlock(packet.pos(), 1.0)
                  || !client.level.getBlockState(packet.pos()).is(ArcaneCauldronBlock.INSTANCE)) return;
            client.setScreen(new AlchemyScreen(packet.pos()));
         });
      });
      ClientPlayNetworking.registerGlobalReceiver(ArcaneCauldronBlock.Stock.ID, (packet, context) -> {
         var client = context.client();
         var player = context.player();
         client.execute(() -> {
            if (client.player == player && client.screen instanceof AlchemyScreen screen) screen.onStock(packet);
         });
      });
      ClientPlayNetworking.registerGlobalReceiver(ArcaneCauldronBlock.Result.ID, (packet, context) -> {
         var client = context.client();
         var player = context.player();
         client.execute(() -> {
            if (client.player == player && client.screen instanceof AlchemyScreen screen) screen.onResult(packet);
         });
      });
      ClientPlayNetworking.registerGlobalReceiver(CaptureBurstS2C.ID, (packet, context) -> {
         var client = context.client();
         var player = context.player();
         client.execute(() -> {
            if (client.player != player || client.level == null
                  || !client.level.dimension().location().equals(packet.dimension())) return;
            CaptureBurst.play(packet.x(), packet.y(), packet.z(), packet.skin(), packet.ballId(), packet.entityId(), packet.targetId());
         });
      });
      ClientLifecycleEvents.CLIENT_STARTED.register(mc -> ChromaTexture.register(mc.getTextureManager()));
      ClientTickEvents.END_CLIENT_TICK.register(mc -> ChromaTexture.expireIdle());
      com.globalbattle.BloodlinePotions.forEachBlock(block ->
          net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putBlock(block,net.minecraft.client.renderer.RenderType.translucent()));
      if (!GlobalBattleCoreMod.isDegraded()) {
         ClientPlayNetworking.registerGlobalReceiver(BattleMarksS2CPayload.ID, (payload, context) -> {
            Map<String, List<BattleMarksClientState.View>> next = new HashMap();

            for(BattleMarksS2CPayload.SideMarks side : payload.sides()) {
               List<BattleMarksClientState.View> views = new ArrayList(side.marks().size());

               for(BattleMarksS2CPayload.Mark m : side.marks()) {
                  views.add(new BattleMarksClientState.View(m.id(), m.stacks(), MarkCatalog.polarityAt(m.polarity())));
               }

               next.put(side.sideId(), views);
            }

            context.client().execute(() -> BattleMarksClientState.replace(payload.battleId(), next));
            if (receivedLog < 3 && !next.isEmpty() && next.values().stream().anyMatch((l) -> !l.isEmpty())) {
               ++receivedLog;
               GlobalBattleCoreMod.LOGGER.info("[GlobalBattle] 收到印记快照 {}", next);
            }

         });
         ClientPlayConnectionEvents.JOIN.register((ClientPlayConnectionEvents.Join)(handler, sender, client) -> BattleMarksClientState.clear());
         ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->BattleMarksClientState.clear());
         GlobalBattleCoreMod.LOGGER.info("[GlobalBattle] 客户端印记同步已就绪。");
      }
   }
}
