package com.globalbattle.client;

import com.globalbattle.marks.MarkCatalog;
import java.util.List;
import java.util.Map;

public final class BattleMarksClientState {
   private static volatile Map<String, List<View>> bySide = Map.of();
   private static volatile boolean everReceived;

   private BattleMarksClientState() {
   }

   public static void replace(Map<String, List<View>> next) {
      everReceived = true;
      bySide = next == null ? Map.of() : next;
   }

   public static boolean everReceived() {
      return everReceived;
   }

   public static void clear() {
      bySide = Map.of();
   }

   public static List<View> of(String sideId) {
      return sideId == null ? List.of() : (List)bySide.getOrDefault(sideId, List.of());
   }

   public static record View(String id, int stacks, MarkCatalog.Polarity polarity) {
   }
}
