package com.globalbattle.client;

import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.net.BattleStageS2CPayload;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class StatStageSource {
   private static final Map<String, Map<String, Integer>> BY_SLOT = new ConcurrentHashMap();
   private static int logged;

   private StatStageSource() {
   }

   public static void replace(Iterable<BattleStageS2CPayload.SlotStage> slots) {
      Map<String, Map<String, Integer>> next = new LinkedHashMap();
      if (slots != null) {
         for(BattleStageS2CPayload.SlotStage s : slots) {
            if (s != null && s.slot() != null && !s.slot().isEmpty()) {
               Map<String, Integer> table = new LinkedHashMap();
               int n = Math.min(s.statIds().size(), s.stages().size());

               for(int i = 0; i < n; ++i) {
                  String id = MarkChipRenderer.canonicalStatId((String)s.statIds().get(i));
                  Integer v = (Integer)s.stages().get(i);
                  if (id != null && v != null && v != 0) {
                     table.put(id, v);
                  }
               }

               if (!table.isEmpty()) {
                  next.put(s.slot(), table);
               }
            }
         }
      }

      BY_SLOT.clear();
      BY_SLOT.putAll(next);
      if (!next.isEmpty() && logged < 4) {
         ++logged;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 段位快照收到 表={}（第 {} 包）", next, logged);
      }

   }

   public static Map<String, Integer> forSlot(String slot) {
      if (slot == null) {
         return Collections.emptyMap();
      } else {
         Map<String, Integer> m = (Map)BY_SLOT.get(slot);
         return m == null ? Collections.emptyMap() : m;
      }
   }

   public static void clear() {
      BY_SLOT.clear();
      logged = 0;
   }
}
