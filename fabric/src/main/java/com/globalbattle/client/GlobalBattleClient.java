package com.globalbattle.client;

import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.marks.MarkCatalog;
import com.globalbattle.net.BattleMarksS2CPayload;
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
