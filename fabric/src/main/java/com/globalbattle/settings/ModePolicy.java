package com.globalbattle.settings;

import com.cobblemon.mod.common.battles.BattleFormat;
import java.util.LinkedHashSet;
import java.util.function.Supplier;

public final class ModePolicy {
   public static final String ROCO_CLAUSE = "Rocomon Roco Clause";
   public static final String POKEMON_CLAUSE = "Rocomon Pokemon Mode";
   private static final ThreadLocal<Boolean> CURRENT = new ThreadLocal();

   private ModePolicy() {
   }

   public static Boolean current() {
      return (Boolean)CURRENT.get();
   }

   public static boolean roco(BattleFormat var0) {
      return var0.getRuleSet().contains("Rocomon Roco Clause");
   }

   public static BattleFormat format(BattleFormat var0, boolean var1) {
      LinkedHashSet var2 = new LinkedHashSet(var0.getRuleSet());
      var2.remove("Rocomon Roco Clause");
      var2.remove("Rocomon Pokemon Mode");
      var2.add(var1 ? "Rocomon Roco Clause" : "Rocomon Pokemon Mode");
      if (var1) {
         var2.add("Bag Clause");
      }

      return var0.copy(var0.getMod(), var0.getBattleType(), var2, var0.getGen(), var0.getAdjustLevel());
   }

   public static <T> T with(boolean var0, Supplier<T> var1) {
      Boolean var2 = (Boolean)CURRENT.get();
      CURRENT.set(var0);

      Object var3;
      try {
         var3 = var1.get();
      } finally {
         if (var2 == null) {
            CURRENT.remove();
         } else {
            CURRENT.set(var2);
         }

      }

      return (T)var3;
   }
}
