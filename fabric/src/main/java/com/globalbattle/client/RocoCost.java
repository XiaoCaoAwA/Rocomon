package com.globalbattle.client;

import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.moves.categories.DamageCategories;
import com.cobblemon.mod.common.battles.MoveTarget;
import com.globalbattle.data.RocoScripts;
import java.util.Locale;
import java.util.Set;

public final class RocoCost {
   public static final int MIN = 1;
   public static final int MAX = 8;
   public static final int[][] POWER_TIERS = new int[][]{{35, 1}, {55, 2}, {70, 3}, {85, 4}, {100, 5}, {120, 6}};
   public static final int STATUS = 2;
   public static final int STATUS_PRIORITY = 3;
   public static final int OHKO = 8;
   public static final int VARIABLE = 3;
   public static final int VARIABLE_POWER = 1;
   public static final int OHKO_ACCURACY = 30;
   public static final int ACC_MIN = 90;
   public static final int ACC_PENALTY = 1;
   public static final int SECONDARY_MIN = 30;
   public static final int SECONDARY_BONUS = 1;
   public static final int NATIVE_BASE = 2;
   public static final int[][] NATIVE_POWER_STEPS = new int[][]{{120, 3}, {90, 2}, {60, 1}};
   public static final Set<String> NATIVE_MULTI_TARGET = Set.of("all", "allAdjacent", "allAdjacentFoes", "allies", "allySide", "allyTeam", "foeSide");
   public static final int NATIVE_CHANCE_MIN = 30;
   public static final int NATIVE_OHKO_ACCURACY = 30;
   public static final int NATIVE_MIN = 1;
   public static final int NATIVE_MAX = 8;

   private RocoCost() {
   }

   public static boolean isRoco(String id) {
      return RocoScripts.move(id) != null;
   }

   public static int of(Move move) {
      return move == null ? 2 : ofTemplate(move.getTemplate());
   }

   public static int ofTemplate(MoveTemplate t) {
      if (t == null) {
         return 2;
      } else {
         String id = t.getName() == null ? "" : t.getName().toLowerCase(Locale.ROOT);
         RocoScripts.MoveMeta meta = RocoScripts.move(id);
         if (meta != null && meta.energy() != Integer.MIN_VALUE) {
            return meta.energy();
         } else {
            return meta == null ? nativeFormula(t) : formula(t);
         }
      }
   }

   private static int nativeFormula(MoveTemplate t) {
      boolean status = t.getDamageCategory() == DamageCategories.INSTANCE.getSTATUS();
      double p = t.getPower();
      int c = 2;
      if (!status) {
         for(int[] s : NATIVE_POWER_STEPS) {
            if (p >= (double)s[0]) {
               c += s[1];
               break;
            }
         }
      }

      MoveTarget tg = t.getTarget();
      if (tg != null && NATIVE_MULTI_TARGET.contains(tg.name())) {
         ++c;
      }

      if (!status && bestSecondaryChance(t) >= (double)30.0F) {
         ++c;
      }

      if (!status && p <= (double)1.0F && accuracy(t) <= (double)30.0F) {
         ++c;
      }

      return clampNative(c);
   }

   private static int clampNative(int c) {
      return Math.min(8, Math.max(1, c));
   }

   private static int formula(MoveTemplate t) {
      boolean status = t.getDamageCategory() == DamageCategories.INSTANCE.getSTATUS();
      if (status) {
         return t.getPriority() > 0 ? 3 : 2;
      } else {
         double p = t.getPower();
         double acc = accuracy(t);
         if (p <= (double)1.0F) {
            return acc <= (double)30.0F ? 8 : 3;
         } else {
            int c = tier(p);
            if (acc < (double)90.0F) {
               --c;
            }

            if (bestSecondaryChance(t) >= (double)30.0F) {
               ++c;
            }

            return clamp(c);
         }
      }
   }

   private static double accuracy(MoveTemplate t) {
      double a = t.getAccuracy();
      return a <= (double)0.0F ? (double)100.0F : a;
   }

   private static int tier(double p) {
      for(int[] t : POWER_TIERS) {
         if (p <= (double)t[0]) {
            return t[1];
         }
      }

      return 8;
   }

   private static double bestSecondaryChance(MoveTemplate t) {
      Double[] chances = t.getEffectChances();
      if (chances == null) {
         return (double)0.0F;
      } else {
         double best = (double)0.0F;

         for(Double c : chances) {
            if (c != null && c > best) {
               best = c;
            }
         }

         return best;
      }
   }

   private static int clamp(int c) {
      return Math.min(8, Math.max(1, c));
   }
}
