package com.globalbattle.battle;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.moves.Moves;
import com.globalbattle.api.MoveUsageRecord;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class MoveInfoResolver {
   private static final Map<String, MoveTemplate> BY_DISPLAY_NAME = new ConcurrentHashMap();
   private static final Map<String, MoveTemplate> BY_NORM_NAME = new ConcurrentHashMap();
   private static volatile boolean indexed;

   private static String norm(String s) {
      return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
   }

   private static String displayKey(String s) {
      return s == null ? "" : s.trim().toLowerCase(Locale.ROOT);
   }

   private static void ensureIndex() {
      if (!indexed) {
         synchronized(MoveInfoResolver.class) {
            if (!indexed) {
               for(MoveTemplate t : Moves.all()) {
                  try {
                     String dn = t.getDisplayName().getString();
                     if (dn != null && !dn.isEmpty()) {
                        BY_DISPLAY_NAME.putIfAbsent(displayKey(dn), t);
                     }
                  } catch (Exception var5) {
                  }

                  String n = t.getName();
                  if (n != null) {
                     BY_NORM_NAME.putIfAbsent(norm(n), t);
                  }
               }

               indexed = !BY_DISPLAY_NAME.isEmpty() || !BY_NORM_NAME.isEmpty();
            }
         }
      }

   }

   public static void resolve(String token, MoveUsageRecord out) {
      if (token != null && !token.isBlank()) {
         String raw = token.trim();
         out.moveName = raw;
         out.moveId = null;
         out.type = null;
         out.damageClass = "unknown";
         out.basePower = -1;
         out.priority = 0;

         try {
            ensureIndex();
            MoveTemplate t = null;
            String dk = displayKey(raw);
            MoveTemplate dn = (MoveTemplate)BY_DISPLAY_NAME.get(dk);
            if (dn != null && dn.getName() != null && !dn.getName().isEmpty()) {
               t = dn;
            }

            if (t == null) {
               MoveTemplate direct = Moves.getByName(raw.toLowerCase(Locale.ROOT));
               if (direct != null) {
                  t = direct;
               }
            }

            if (t == null) {
               String nk = norm(raw);
               if (!nk.isEmpty()) {
                  MoveTemplate ni = (MoveTemplate)BY_NORM_NAME.get(nk);
                  if (ni != null && !norm(ni.getName()).equals(nk)) {
                     t = ni;
                  }
               }
            }

            if (t == null || t.getName() == null || t.getName().isBlank()) {
               return;
            }

            out.moveId = t.getName();

            try {
               out.type = t.getElementalType() == null ? null : t.getElementalType().getName();
            } catch (Exception var9) {
            }

            try {
               String dc = String.valueOf(t.getDamageCategory()).toLowerCase(Locale.ROOT);
               out.damageClass = dc.contains("phys") ? "physical" : (dc.contains("special") ? "special" : (dc.contains("status") ? "status" : dc));
            } catch (Exception var8) {
            }

            out.basePower = (int)Math.round(t.getPower());
            out.priority = t.getPriority();
         } catch (Exception var10) {
         }
      }

   }

   public static Map<String, Integer> stats() {
      ensureIndex();
      Map<String, Integer> m = new HashMap();
      m.put("displayNames", BY_DISPLAY_NAME.size());
      m.put("normNames", BY_NORM_NAME.size());
      return m;
   }
}
