package com.globalbattle.client;

import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.net.BattleEnergyS2CPayload;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class EnergyClientState {
   private static final Snap DEFAULT = new Snap(10, 10, 0);
   private static volatile Map<String, Snap> BY_SLOT = Map.of();
   private static volatile Map<String, Integer> COSTS = Map.of();
   private static volatile String OUR_SLOT = "";
   private static volatile boolean everReceived;
   private static int gotLog;
   private static int readLog;

   private EnergyClientState() {
   }

   public static void replace(List<BattleEnergyS2CPayload.SlotEnergy> slots) {
      Map<String, Snap> next = new HashMap();
      Map<String, Integer> costs = new HashMap();

      for(BattleEnergyS2CPayload.SlotEnergy s : slots) {
         if (s != null) {
            String slot = slotOf(s.slot());
            if (!slot.isEmpty()) {
               int max = Math.max(1, s.max());
               next.put(slot, new Snap(Math.max(0, Math.min(max, s.energy())), max, Math.max(0, s.pending())));
               int n = Math.min(s.moveIds().size(), s.costs().size());

               for(int i = 0; i < n; ++i) {
                  String id = (String)s.moveIds().get(i);
                  if (id != null && !id.isEmpty()) {
                     costs.put(slot + "|" + id.toLowerCase(Locale.ROOT), Math.max(0, (Integer)s.costs().get(i)));
                  }
               }
            }
         }
      }

      BY_SLOT = Map.copyOf(next);
      COSTS = Map.copyOf(costs);
      everReceived = !next.isEmpty();
      if (gotLog < 3) {
         ++gotLog;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 能量收包 槽位={} 首个={} 能耗表={} 条", new Object[]{next.keySet(), next.values().stream().findFirst().map((sx) -> {
            int var10000 = sx.energy();
            return var10000 + "/" + sx.max();
         }).orElse("-"), costs.size()});
      }

   }

   public static void clear() {
      BY_SLOT = Map.of();
      COSTS = Map.of();
      OUR_SLOT = "";
      everReceived = false;
      gotLog = 0;
      readLog = 0;
   }

   public static boolean everReceived() {
      return everReceived;
   }

   public static Snap forSlot(String sideId, int index, boolean ourCard) {
      String slot = slotOf(sideId, index);
      if (ourCard && !slot.isEmpty()) {
         OUR_SLOT = slot;
      }

      Snap s = (Snap)BY_SLOT.get(slot);
      if (readLog < 4) {
         ++readLog;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 能量徽章 查表键={} 我方卡={} 命中={} 值={} 收到的键={}", new Object[]{slot, ourCard, s != null, s != null ? s.energy() + "/" + s.max() : "默认10/10", BY_SLOT.keySet()});
      }

      return s != null ? s : DEFAULT;
   }

   public static String slotOf(String sideId, int index) {
      if (sideId != null && sideId.length() >= 2) {
         char letter = (char)(97 + Math.max(0, Math.min(2, index)));
         String var10000 = sideId.trim().toLowerCase(Locale.ROOT);
         return var10000 + letter;
      } else {
         return "";
      }
   }

   public static String slotOf(String raw) {
      String s = raw == null ? "" : raw.trim();
      int cut = s.length();

      for(int i = 0; i < s.length(); ++i) {
         char c = s.charAt(i);
         boolean alnum = c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9';
         if (!alnum) {
            cut = i;
            break;
         }
      }

      return s.substring(0, cut).toLowerCase(Locale.ROOT);
   }

   public static String ourSlot() {
      return OUR_SLOT;
   }

   public static Snap ours() {
      Snap s = (Snap)BY_SLOT.get(OUR_SLOT);
      return s != null ? s : DEFAULT;
   }

   public static int cost(String moveId) {
      if (moveId != null && !OUR_SLOT.isEmpty()) {
         String var10001 = OUR_SLOT;
         Integer c = (Integer)COSTS.get(var10001 + "|" + moveId.toLowerCase(Locale.ROOT));
         return c == null ? -1 : c;
      } else {
         return -1;
      }
   }

   public static boolean hasCosts() {
      return !OUR_SLOT.isEmpty() && COSTS.keySet().stream().anyMatch((k) -> k.startsWith(OUR_SLOT + "|"));
   }

   public static String costKeysForOurSlot() {
      if (OUR_SLOT.isEmpty()) {
         return "";
      } else {
         String head = OUR_SLOT + "|";
         StringBuilder sb = new StringBuilder();

         for(String k : COSTS.keySet()) {
            if (k.startsWith(head)) {
               if (sb.length() > 0) {
                  sb.append(',');
               }

               sb.append(k.substring(head.length()));
               if (sb.length() > 96) {
                  sb.append('…');
                  break;
               }
            }
         }

         return sb.toString();
      }
   }

   public static record Snap(int energy, int max, int pending) {
   }
}
