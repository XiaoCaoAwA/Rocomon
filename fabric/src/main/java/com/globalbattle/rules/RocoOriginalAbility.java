package com.globalbattle.rules;

import com.cobblemon.mod.common.api.abilities.Ability;
import com.cobblemon.mod.common.api.abilities.AbilityPool;
import com.cobblemon.mod.common.api.abilities.PotentialAbility;
import com.cobblemon.mod.common.api.pokemon.feature.SpeciesFeature;
import com.cobblemon.mod.common.api.pokemon.feature.StringSpeciesFeature;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.abilities.HiddenAbility;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.data.RocoScripts;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class RocoOriginalAbility {
   public static final String KEY = "roco_original_ability";
   public static final String KEY_CHOICE = "roco_ability_choice";
   private static final String NONE = "none";
   private static volatile long choosingUntil = 0L;
   private static final long CHOOSING_NS = 1000000000L;
   private static final Set<String> LOGGED = new HashSet();
   private static int logged;

   private RocoOriginalAbility() {
   }

   public static boolean choosing() {
      return System.nanoTime() < choosingUntil;
   }

   public static void beginChoice() {
      choosingUntil = System.nanoTime() + 1000000000L;
   }

   public static void endChoice() {
      choosingUntil = 0L;
   }

   public static boolean manual(Pokemon mon) {
      String v = raw(mon, "roco_ability_choice");
      return v != null && !v.isEmpty() && !"none".equals(v);
   }

   public static void noteManual(Pokemon mon, String chosen) {
      try {
         if (mon == null || mon.isClient$common()) {
            return;
         }

         if (!MonRules.isRocoSide(mon)) {
            return;
         }

         String v = lower(chosen);
         if (v == null || v.isEmpty() || isRocoAbility(v)) {
            return;
         }

         write(mon, "roco_ability_choice", v);
         write(mon, "roco_original_ability", v);
         log("改变特性的道具换成玩家自己选的那一枚", mon, v, v, "玩家用道具换的（两套玩法都算合法变更）");
      } catch (Throwable var3) {
      }

   }

   public static String read(Pokemon mon) {
      String v = raw(mon, "roco_original_ability");
      if (v != null && !v.isEmpty() && !"none".equals(v)) {
         return isRocoAbility(v) ? null : v;
      } else {
         return null;
      }
   }

   public static void capture(Pokemon mon, Ability cur) {
      try {
         if (mon == null || cur == null) {
            return;
         }

         if (mon.isClient$common()) {
            return;
         }

         if (!MonRules.isRocoSide(mon)) {
            return;
         }

         String stored = raw(mon, "roco_original_ability");
         if (stored != null && !stored.isEmpty() && !"none".equals(stored) && !isRocoAbility(stored)) {
            return;
         }

         String name = lower(cur.getName());
         if (name == null || name.isEmpty()) {
            return;
         }

         if (!isRocoAbility(name)) {
            write(mon, "roco_original_ability", name);
            log("原始特性已记下", mon, name, name, "字段那一枚本来就是原生的");
            return;
         }

         migrate(mon, cur, name);
      } catch (Throwable var4) {
      }

   }

   public static void noteChanged(Pokemon mon, String nativeAbility) {
      try {
         if (mon == null || mon.isClient$common()) {
            return;
         }

         if (!MonRules.isRocoSide(mon)) {
            return;
         }

         String v = lower(nativeAbility);
         if (v == null || v.isEmpty() || isRocoAbility(v)) {
            return;
         }

         write(mon, "roco_original_ability", v);
         log("原始特性随合法变更更新", mon, v, v, "改变特性的道具");
      } catch (Throwable var3) {
      }

   }

   private static void migrate(Pokemon mon, Ability cur, String dirty) {
      List<String> pool = poolOf(mon);
      String hit = null;
      String src = null;
      if (pool != null && !pool.isEmpty()) {
         int i = cur.getIndex();
         String at = i >= 0 && i < pool.size() ? bare(lower((String)pool.get(i))) : null;
         if (at != null && !at.isEmpty() && !isRocoAbility(at)) {
            hit = at;
            src = "AbilityIndex 指针";
         } else {
            List<String> ok = new ArrayList();

            for(String a : pool) {
               String b = bare(lower(a));
               if (b != null && !b.isEmpty() && !isRocoAbility(b) && !ok.contains(b)) {
                  ok.add(b);
               }
            }

            if (ok.size() == 1) {
               hit = (String)ok.get(0);
               src = "池里唯一非洛克候选";
            } else if (!ok.isEmpty()) {
               hit = (String)ok.get(0);
               src = "兜底：信息缺失（不是玩家当初那枚）";
            }
         }
      }

      if (hit == null) {
         log("旧档特性迁移未做", mon, dirty, "-", "拿不到这只的特性池");
      } else {
         write(mon, "roco_original_ability", hit);
         log("旧档特性已迁移", mon, dirty, hit, src);
      }
   }

   private static List<String> poolOf(Pokemon mon) {
      try {
         AbilityPool pool = mon.getForm().getAbilities();
         if (pool == null) {
            return null;
         } else {
            List<String> out = new ArrayList();

            for(PotentialAbility pa : pool) {
               if (pa != null && pa.getTemplate() != null) {
                  String n = pa.getTemplate().getName();
                  if (n != null && !n.isEmpty()) {
                     out.add(pa instanceof HiddenAbility ? "h:" + n : n);
                  }
               }
            }

            return out;
         }
      } catch (Throwable var6) {
         return null;
      }
   }

   private static String raw(Pokemon mon, String key) {
      try {
         List<SpeciesFeature> fs = mon.getFeatures();
         if (fs == null) {
            return null;
         }

         for(SpeciesFeature f : fs) {
            if (f != null && key.equalsIgnoreCase(f.getName())) {
               if (f instanceof StringSpeciesFeature) {
                  return lower(((StringSpeciesFeature)f).getValue());
               }

               return null;
            }
         }
      } catch (Throwable var5) {
      }

      return null;
   }

   private static void write(Pokemon mon, String key, String value) {
      try {
         List<SpeciesFeature> fs = mon.getFeatures();
         if (fs == null) {
            return;
         }

         for(SpeciesFeature f : fs) {
            if (f instanceof StringSpeciesFeature && key.equalsIgnoreCase(f.getName())) {
               ((StringSpeciesFeature)f).setValue(value);
               mon.markFeatureDirty(f);
               return;
            }
         }

         StringSpeciesFeature made = new StringSpeciesFeature(key, value);

         try {
            fs.add(made);
         } catch (Throwable var7) {
            List<SpeciesFeature> copy = new ArrayList(fs);
            copy.add(made);
            mon.setFeatures(copy);
         }

         mon.markFeatureDirty(made);
      } catch (Throwable var8) {
      }

   }

   private static boolean isRocoAbility(String name) {
      if (name != null && !name.isEmpty()) {
         try {
            return RocoScripts.ability(bare(name.toLowerCase())) != null;
         } catch (Throwable var2) {
            return false;
         }
      } else {
         return false;
      }
   }

   private static void log(String what, Pokemon mon, String from, String to, String src) {
      try {
         String key = what + "|" + String.valueOf(mon == null ? "?" : mon.getUuid()) + "|" + from + ">" + to;
         synchronized(LOGGED) {
            if (logged >= 24 || LOGGED.contains(key)) {
               return;
            }

            LOGGED.add(key);
            ++logged;
         }

         GlobalBattleCoreMod.LOGGER.info("[Rocomon] {} 宠={} 字段里={} 记为={} 来源={}", new Object[]{what, RocoAbilityMap.slugOf(mon), from, to, src});
      } catch (Throwable var9) {
      }

   }

   private static String lower(String s) {
      return s == null ? null : s.toLowerCase(Locale.ROOT);
   }

   private static String bare(String a) {
      return a != null && a.startsWith("h:") ? a.substring(2) : a;
   }
}
