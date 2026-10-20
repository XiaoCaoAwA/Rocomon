package com.globalbattle.client;

import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.api.types.ElementalTypes;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.github.yajatkaul.mega_showdown.utils.TypeEffectivenessUtils;
import com.globalbattle.rules.MonRules;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class RocoTypeMatchup {
   public static final double CAP = (double)3.0F;
   private static final double UNKNOWN = (double)-99.0F;

   private RocoTypeMatchup() {
   }

   public static boolean covers(Pokemon mon) {
      return mon != null && MonRules.hasRocoType(mon);
   }

   public static Buckets compute(Pokemon mon) {
      List<String> defs = new ArrayList();

      for(ElementalType t : mon.getTypes()) {
         String id = showdownId(t);
         if (id == null) {
            return null;
         }

         defs.add(id);
      }

      if (defs.isEmpty()) {
         return null;
      } else {
         boolean rocoDefender = covers(mon);
         Buckets b = new Buckets();

         for(ElementalType atk : ElementalTypes.all()) {
            String a = showdownId(atk);
            if (a != null) {
               double eff = (double)1.0F;
               boolean miss = false;

               for(String d : defs) {
                  double one = TypeEffectivenessUtils.getEffectiveness(a, d);
                  if (one == (double)-99.0F) {
                     miss = true;
                     break;
                  }

                  eff *= one;
               }

               if (miss) {
                  return null;
               }

               if (rocoDefender && eff > (double)3.0F) {
                  eff = (double)3.0F;
               }

               if (eff == (double)0.0F) {
                  b.immunities.add(atk);
               } else if (eff >= (double)2.0F) {
                  b.x4Weaknesses.add(atk);
               } else if (eff > (double)1.0F) {
                  b.x2Weaknesses.add(atk);
               } else if (eff <= (double)0.25F) {
                  b.x4Resistances.add(atk);
               } else if (eff < (double)1.0F) {
                  b.x2Resistances.add(atk);
               }
            }
         }

         return b;
      }
   }

   public static boolean isRocoName(String name) {
      if (name == null) {
         return false;
      } else {
         String id = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
         return id.length() > 4 && id.startsWith("roco");
      }
   }

   public static Double single(String attacker, String defender) {
      if (attacker != null && defender != null) {
         double e = TypeEffectivenessUtils.getEffectiveness(attacker.toLowerCase(Locale.ROOT), defender.toLowerCase(Locale.ROOT));
         return e == (double)-99.0F ? null : e;
      } else {
         return null;
      }
   }

   public static ElementalType byName(String name) {
      if (name == null) {
         return null;
      } else {
         String want = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
         if (want.isEmpty()) {
            return null;
         } else {
            for(ElementalType t : ElementalTypes.all()) {
               if (t != null) {
                  for(String cand : new String[]{t.getShowdownId(), t.getName()}) {
                     if (cand != null && want.equals(cand.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", ""))) {
                        return t;
                     }
                  }
               }
            }

            return null;
         }
      }
   }

   public static List<String> rocoAttackers() {
      List<String> out = new ArrayList();

      for(ElementalType t : ElementalTypes.all()) {
         String id = showdownId(t);
         if (isRocoName(id)) {
            out.add(id);
         }
      }

      return out;
   }

   private static String showdownId(ElementalType t) {
      if (t == null) {
         return null;
      } else {
         String id = t.getShowdownId();
         return id != null && !id.isBlank() ? id.toLowerCase(Locale.ROOT) : null;
      }
   }

   public static final class Buckets {
      public final List<ElementalType> x4Weaknesses = new ArrayList();
      public final List<ElementalType> x2Weaknesses = new ArrayList();
      public final List<ElementalType> x2Resistances = new ArrayList();
      public final List<ElementalType> x4Resistances = new ArrayList();
      public final List<ElementalType> immunities = new ArrayList();
   }
}
