package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.api.BattleMemory;
import com.globalbattle.api.MarkState;
import com.globalbattle.api.SideMemory;
import com.globalbattle.marks.MarkCatalog;
import com.globalbattle.net.BattleMarksS2CPayload;
import com.globalbattle.net.BattleNetworking;
import java.util.ArrayList;
import java.util.List;

public final class MarksSync {
   private MarksSync() {
   }

   public static void pushIfChanged(PokemonBattle battle, BattleMemory mem) {
      if (battle != null && mem != null && !MarkSnapshotSync.active(battle)) {
         List<BattleMarksS2CPayload.SideMarks> sides = new ArrayList(mem.sides.size());
         StringBuilder sig = new StringBuilder();
         int total = 0;

         for(SideMemory side : mem.sides.values()) {
            List<BattleMarksS2CPayload.Mark> marks = new ArrayList(side.marks.size());

            for(MarkState m : side.marks.values()) {
               if (MarkCatalog.tracks(m.id)) {
                  marks.add(new BattleMarksS2CPayload.Mark(m.id, Math.max(1, m.stacks), MarkCatalog.polarityIndex(MarkCatalog.polarityOf(m.id))));
               }
            }

            total += marks.size();
            sides.add(new BattleMarksS2CPayload.SideMarks(side.sideId, marks));
            sig.append(side.sideId).append('{');

            for(BattleMarksS2CPayload.Mark m : marks) {
               sig.append(m.id()).append(':').append(m.stacks()).append(':').append(m.polarity()).append(',');
            }

            sig.append('}');
         }

         String signature = sig.toString();
         if (!signature.equals(mem.pushedMarksSignature)) {
            mem.pushedMarksSignature = signature;
            if (total > 0) {
               GlobalBattleCoreMod.LOGGER.info("[GlobalBattle] 印记快照变化 battle={} {}", mem.battleId, sig);
            }

            BattleNetworking.sendToBattle(battle, new BattleMarksS2CPayload(battle.getBattleId(), sides));
         }
      }
   }
}
