package com.globalbattle.client;

import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.api.types.ElementalTypes;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.github.yajatkaul.mega_showdown.utils.TypeEffectivenessUtils;
import com.globalbattle.rules.SystemSwitches;
import com.globalbattle.rules.Bloodline;
import com.globalbattle.settings.ModePolicy;
import com.cobblemon.mod.common.client.CobblemonClient;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class RocoTypeMatchup {
   public static final double CAP = (double)3.0F;
   private static final double UNKNOWN = (double)-99.0F;

   private static final java.util.Map<String,java.util.Map<String,Double>> charts=new java.util.concurrent.ConcurrentHashMap<>();
   private static double chart(String attacker,String defender){
      var row=charts.computeIfAbsent(defender,id->{
         var values=new java.util.HashMap<String,Double>();
         try(var stream=RocoTypeMatchup.class.getResourceAsStream("/data/rocomon/mega_showdown/showdown/typecharts/"+id+".js")){
            if(stream!=null){
               var data=com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(stream,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("damageTaken");
               data.entrySet().forEach(e->values.put(e.getKey().toLowerCase(Locale.ROOT),switch(e.getValue().getAsInt()){
                  case 1 -> 2d; case 2 -> .5d; case 3 -> 0d; default -> 1d;
               }));
            }
         }catch(Exception ignored){}
         return values;
      });
      Double value=row.get(attacker);
      if (value != null) return value;
      if (Bloodline.TYPES.contains(attacker) && Bloodline.TYPES.contains(defender)) return 1d;
      return TypeEffectivenessUtils.getEffectiveness(attacker,defender);
   }

   private RocoTypeMatchup() {
   }

   public static boolean inRocoBattle() {
      var battle = CobblemonClient.INSTANCE.getBattle();
      var format = battle == null ? null : battle.getBattleFormat();
      if (format != null) {
         if (ModePolicy.roco(format)) return true;
         if (format.getRuleSet().contains(ModePolicy.POKEMON_CLAUSE)) return false;
      }
      return SystemSwitches.rocoBattleSystem();
   }

   public static float rocoEffectiveness(String attack, String primary, String secondary) {
      String atk = Bloodline.rocoType(attack);
      if (atk.isEmpty()) return 1f;
      String first = Bloodline.rocoType(primary), second = Bloodline.rocoType(secondary);
      double result = first.isEmpty() ? 1d : chart(atk, first);
      if (!second.isEmpty() && !second.equals(first)) result *= chart(atk, second);
      return (float)multiplier(result,true);
   }

   public static boolean covers(Pokemon mon) {
      return mon != null && mon.getSpecies()!=null;
   }

   public static boolean allowedAttack(String id,boolean roco){
      if(id==null)return false;
      return roco ? com.globalbattle.rules.Bloodline.TYPES.contains(id)
          : java.util.Set.of("normal","fire","water","electric","grass","ice","fighting","poison","ground","flying","psychic","bug","rock","ghost","dragon","dark","steel","fairy","rocolight").contains(id);
   }

   public static double multiplier(double value,boolean roco){
      return Math.min(value,roco?CAP:4d);
   }

   public static Buckets compute(Pokemon mon) {
      boolean rocoDefender = inRocoBattle();
      List<String> defs = new ArrayList<>();

      for(ElementalType t : mon.getTypes()) {
         String id = showdownId(t);
         if (id == null) {
            return null;
         }

         if(rocoDefender)id=Bloodline.rocoType(id);
         if(!id.isEmpty() && !defs.contains(id))defs.add(id);
      }

      if (defs.isEmpty()) {
         return null;
      } else {
         Buckets b = new Buckets();

         var seen=new java.util.HashSet<String>();
         for(ElementalType atk : ElementalTypes.all()) {
            String a = showdownId(atk);
            if (allowedAttack(a,rocoDefender) && seen.add(a)) {
               double eff = (double)1.0F;
               boolean miss = false;

               for(String d : defs) {
                  double one = chart(a,d);
                  if (one == (double)-99.0F) {
                     miss = true;
                     break;
                  }

                  eff *= one;
               }

               if (miss) {
                  continue;
               }

               eff=multiplier(eff,rocoDefender);

               if (eff == (double)0.0F) {
                  b.immunities.add(atk);
               } else if (eff >= (rocoDefender ? 3.0 : 4.0)) {
                  b.x4Weaknesses.add(atk);
               } else if (eff >= 2.0) {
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
         double e = chart(attacker.toLowerCase(Locale.ROOT), defender.toLowerCase(Locale.ROOT));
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

   public static List<String> rocoAttackers() { return modeAttackers(true); }

   public static List<String> modeAttackers(boolean roco) {
      List<String> out = new ArrayList();

      for(ElementalType t : ElementalTypes.all()) {
         String id = showdownId(t);
         if (allowedAttack(id,roco)) {
            out.add(id);
         }
      }

      return out;
   }

   public static String showdownId(ElementalType t) {
      if (t == null) {
         return null;
      } else {
         String id = t.getShowdownId();
         return id != null && !id.isBlank() ? id.toLowerCase(Locale.ROOT) : t.getName().toLowerCase(Locale.ROOT);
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
