package com.globalbattle.battle;

import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.UUID;

public final class RocoLedgerTable {
   public static final Ledger EMPTY = new Ledger("", 0, 0);
   static final int MAX_SIDES = 4;
   static final int ABS_MAX_POINTS = 100000;

   private RocoLedgerTable() {
   }

   public static Ledger parse(String body) {
      if (body == null) {
         return null;
      } else {
         String[] f = body.split("\\|", -1);
         if (f.length < 2) {
            return null;
         } else {
            String side = sideOf(f[0]);
            if (side.isEmpty()) {
               return null;
            } else {
               int points = clamp(num(f[1], 0), 0, 100000);
               int max = f.length >= 3 ? clamp(num(f[2], 0), 0, 100000) : 0;
               return new Ledger(side, points, max);
            }
         }
      }
   }

   static String sideOf(String raw) {
      String s = raw == null ? "" : raw.trim();

      int i;
      for(i = 0; i < s.length(); ++i) {
         char c = s.charAt(i);
         boolean ok = c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9';
         if (!ok) {
            break;
         }
      }

      return s.substring(0, i).toLowerCase(Locale.ROOT);
   }

   private static int num(String s, int fallback) {
      try {
         return Integer.parseInt(s.trim());
      } catch (RuntimeException var3) {
         return fallback;
      }
   }

   private static int clamp(int v, int lo, int hi) {
      return v < lo ? lo : Math.min(v, hi);
   }

   public static String signature(Collection<Ledger> rows) {
      Map<String, Ledger> sorted = new TreeMap();
      if (rows != null) {
         for(Ledger l : rows) {
            if (l != null && !l.side().isEmpty()) {
               sorted.put(l.side(), l);
               if (sorted.size() >= 4) {
                  break;
               }
            }
         }
      }

      StringBuilder sb = new StringBuilder();

      for(Ledger l : sorted.values()) {
         sb.append(l.side()).append('=').append(l.points()).append('/').append(l.max()).append(';');
      }

      return sb.toString();
   }

   public static boolean shouldSend(String lastSig, UUID lastBattle, String sig, UUID battle) {
      if (battle == null) {
         return false;
      } else if (!battle.equals(lastBattle)) {
         return true;
      } else {
         return !Objects.equals(lastSig, sig);
      }
   }

   public static boolean shouldDrop(boolean ended, boolean registered) {
      return ended || !registered;
   }

   public static record Ledger(String side, int points, int max) {
   }
}
