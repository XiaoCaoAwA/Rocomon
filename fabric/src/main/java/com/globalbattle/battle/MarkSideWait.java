package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.data.RocoScripts;
import com.globalbattle.marks.MarkCatalog;
import com.globalbattle.util.Ids;

public final class MarkSideWait {
   private static int logged;

   private MarkSideWait() {
   }

   public static float secondsFor(BattleMessage message, float seconds) {
      if (message == null) {
         return seconds;
      } else {
         String shown = message.argumentAt(1);
         if (shown == null) {
            return seconds;
         } else {
            String id = Ids.toId(shown);
            if (!MarkCatalog.tracks(id) && !RocoScripts.ledger(id)) {
               return seconds;
            } else {
               if (logged < 3) {
                  ++logged;
                  GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克阵营增减行不再等 2 秒 效果={} 原秒={}", id, seconds);
               }

               return 0.0F;
            }
         }
      }
   }
}
