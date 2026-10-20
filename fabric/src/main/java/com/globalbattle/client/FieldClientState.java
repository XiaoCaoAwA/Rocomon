package com.globalbattle.client;

import com.globalbattle.net.BattleFieldS2CPayload;

public final class FieldClientState {
   private static volatile Current current = new Current("", "");
   private static volatile boolean everReceived;

   private FieldClientState() {
   }

   public static void replace(BattleFieldS2CPayload payload) {
      everReceived = true;
      current = payload != null && payload.present() ? new Current(payload.kind(), payload.id()) : new Current("", "");
   }

   public static Current current() {
      return current;
   }

   public static boolean everReceived() {
      return everReceived;
   }

   public static void clear() {
      current = new Current("", "");
   }

   public static record Current(String kind, String id) {
      public boolean present() {
         return this.id != null && !this.id.isEmpty() && this.kind != null && !this.kind.isEmpty();
      }
   }
}
