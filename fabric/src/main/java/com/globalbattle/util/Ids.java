package com.globalbattle.util;

import java.util.Locale;

public final class Ids {
   private Ids() {
   }

   public static String toId(String shown) {
      return shown == null ? "" : shown.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
   }
}
