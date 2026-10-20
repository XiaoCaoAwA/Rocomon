package com.globalbattle.client;

import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.net.BattleFengxianS2CPayload;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class RocoLedgerClientState {
   private static final View NONE = new View(0, 0);
   private static volatile Map<String, View> BY_SIDE = Map.of();
   private static int gotLog;

   private RocoLedgerClientState() {
   }

   public static void replace(List<BattleFengxianS2CPayload.RocoLedger> sides) {
      Map<String, View> next = new HashMap();
      if (sides != null) {
         for(BattleFengxianS2CPayload.RocoLedger l : sides) {
            if (l != null && l.side() != null) {
               String k = l.side().trim().toLowerCase(Locale.ROOT);
               if (!k.isEmpty()) {
                  next.put(k, new View(Math.max(0, l.points()), Math.max(0, l.max())));
               }
            }
         }
      }

      BY_SIDE = Map.copyOf(next);
      if (gotLog < 3) {
         ++gotLog;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 奉献账本收到 阵营数={} 明细={}", next.size(), next);
      }

   }

   public static View of(String sideId) {
      if (sideId != null && !sideId.isEmpty()) {
         View v = (View)BY_SIDE.get(sideId.trim().toLowerCase(Locale.ROOT));
         return v == null ? NONE : v;
      } else {
         return NONE;
      }
   }

   public static void clear() {
      BY_SIDE = Map.of();
   }

   public static record View(int points, int max) {
      public boolean known() {
         return this.max > 0;
      }
   }
}
