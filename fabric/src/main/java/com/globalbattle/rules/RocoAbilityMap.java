package com.globalbattle.rules;

import com.cobblemon.mod.common.api.abilities.Abilities;
import com.cobblemon.mod.common.api.abilities.AbilityTemplate;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.Species;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.data.RocoScripts;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.resources.ResourceLocation;

public final class RocoAbilityMap {
   private static final String PATH = "data/rocomon/ability_pairs.json";
   private static final String SIDES_PATH = "data/rocomon/ability_sides.json";
   private static volatile Map<String, Row> table;
   private static volatile Map<String, String> sides;
   private static final Map<String, AbilityTemplate> RESOLVED = new HashMap();
   private static final Set<String> LOGGED = new HashSet();
   private static boolean loggedLoad;
   private static boolean sidesLogged;
   private static int loggedHits;
   private static int pickedLogged;

   private RocoAbilityMap() {
   }

   public static String swapFor(String slug, String current, long seed, List<String> pool) {
      if (slug != null && current != null) {
         try {
            Map<String, Row> t = table();
            boolean rocoSide = SystemSwitches.rocoBattleSystem();
            String own = null;
            boolean holdsOwn = false;
            if (pool != null) {
               for(String a : pool) {
                  if (a != null && !a.isEmpty()) {
                     String b = bare(a);
                     if (RocoScripts.ability(b) != null) {
                        if (b.equalsIgnoreCase(current)) {
                           holdsOwn = true;
                        } else if (own == null) {
                           own = b;
                        }
                     }
                  }
               }
            }

            if (holdsOwn) {
               return null;
            } else if (own != null) {
               return decide(slug, rocoSide, current, own);
            } else {
               Row row = t.isEmpty() ? null : (Row)t.get(slug.toLowerCase());
               boolean onRoco = row != null && contains(row.roco, current);
               boolean onNative = row != null && contains(row.nativeIds, current);
               if (!onRoco && !onNative) {
                  return rocoSide && vanillaOnly(current) ? decide(slug, true, current, pickFromPool(pool, current, seed, slug)) : null;
               } else if (rocoSide) {
                  if (onRoco && legal(current, true)) {
                     return null;
                  } else {
                     String want = pick(row.roco, true, seed, slug);
                     if (want == null && vanillaOnly(current)) {
                        want = pickFromPool(pool, current, seed, slug);
                     }

                     return decide(slug, true, current, want);
                  }
               } else {
                  return onRoco ? null : decide(slug, false, current, pick(row.roco, true, seed, slug));
               }
            }
         } catch (Throwable var13) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static String decide(String slug, boolean rocoSide, String current, String want) {
      if (want != null && !want.equalsIgnoreCase(current)) {
         logSwap(slug, rocoSide, current, want);
         logPick(slug, rocoSide, want);
         return want;
      } else {
         return null;
      }
   }

   public static String sideOf(String name) {
      if (name != null && !name.isEmpty()) {
         try {
            RocoScripts.AbilityMeta m = RocoScripts.ability(bare(name));
            return m == null ? null : m.side();
         } catch (Throwable var2) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static boolean legal(String name, boolean rocoSide) {
      String side = sideOf(name);
      if (side != null && !side.isEmpty() && !"both".equals(side)) {
         return rocoSide ? "roco".equals(side) : "vanilla".equals(side);
      } else {
         return true;
      }
   }

   private static String pick(String[] list, boolean rocoSide, long seed, String slug) {
      if (list != null && list.length != 0) {
         List<String> ok = new ArrayList(list.length);

         for(String a : list) {
            if (a != null && legal(a, rocoSide)) {
               ok.add(a);
            }
         }

         if (ok.isEmpty()) {
            return null;
         } else {
            return (String)ok.get(Math.floorMod(mix(seed, slug, rocoSide), ok.size()));
         }
      } else {
         return null;
      }
   }

   public static boolean vanillaOnly(String name) {
      if (name != null && !name.isEmpty()) {
         try {
            return sides().containsKey(bare(name).toLowerCase());
         } catch (Throwable var2) {
            return false;
         }
      } else {
         return false;
      }
   }

   private static String pickFromPool(List<String> pool, String current, long seed, String slug) {
      if (pool != null && !pool.isEmpty()) {
         List<String> ok = new ArrayList(pool.size());

         for(String a : pool) {
            if (a != null && !a.isEmpty() && !vanillaOnly(a) && legal(a, true) && !bare(a).equalsIgnoreCase(current)) {
               ok.add(a);
            }
         }

         if (ok.isEmpty()) {
            return null;
         } else {
            List<String> plain = new ArrayList(ok.size());

            for(String a : ok) {
               if (!a.startsWith("h:")) {
                  plain.add(a);
               }
            }

            if (!plain.isEmpty()) {
               ok = plain;
            }

            return (String)ok.get(Math.floorMod(mix(seed, slug, true), ok.size()));
         }
      } else {
         return null;
      }
   }

   private static long mix(long seed, String slug, boolean rocoSide) {
      long h = seed ^ (long)(slug == null ? 0 : slug.toLowerCase().hashCode()) << 17 ^ (rocoSide ? -7046029254386353131L : -4417276706812531889L);
      h ^= h >>> 30;
      h *= -4658895280553007687L;
      h ^= h >>> 27;
      h *= -7723592293110705685L;
      return h ^ h >>> 31;
   }

   public static String slugOf(Pokemon mon) {
      try {
         if (mon == null) {
            return null;
         } else {
            Species sp = mon.getSpecies();
            if (sp == null) {
               return null;
            } else {
               ResourceLocation id = sp.getResourceIdentifier();
               return id != null && id.getPath() != null && !id.getPath().isEmpty() ? id.getPath() : sp.showdownId();
            }
         }
      } catch (Throwable var3) {
         return null;
      }
   }

   public static AbilityTemplate template(String name) {
      if (name != null && !name.isEmpty()) {
         String key = bare(name).toLowerCase();
         synchronized(RESOLVED) {
            AbilityTemplate hit = (AbilityTemplate)RESOLVED.get(key);
            if (hit != null) {
               return hit;
            } else {
               AbilityTemplate var10000;
               try {
                  AbilityTemplate got = Abilities.get(key);
                  if (got != null) {
                     RESOLVED.put(key, got);
                  }

                  var10000 = got;
               } catch (Throwable var6) {
                  return null;
               }

               return var10000;
            }
         }
      } else {
         return null;
      }
   }

   private static void logSwap(String slug, boolean rocoSide, String from, String to) {
      try {
         String key = slug + "|" + rocoSide + "|" + from + ">" + to;
         synchronized(LOGGED) {
            if (loggedHits >= 8 || LOGGED.contains(key)) {
               return;
            }

            LOGGED.add(key);
            ++loggedHits;
         }

         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克特性归位 宠={} 洛克玩法={} 字段里={} 归位={}", new Object[]{slug, rocoSide, from, to});
      } catch (Throwable var8) {
      }

   }

   private static boolean contains(String[] arr, String v) {
      if (arr == null) {
         return false;
      } else {
         for(String a : arr) {
            if (a != null && bare(a).equalsIgnoreCase(v)) {
               return true;
            }
         }

         return false;
      }
   }

   private static void logPick(String slug, boolean rocoSide, String picked) {
      try {
         String key = slug + "|" + rocoSide;
         synchronized(LOGGED) {
            if (pickedLogged >= 8 || LOGGED.contains("pick:" + key)) {
               return;
            }

            LOGGED.add("pick:" + key);
            ++pickedLogged;
         }

         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 特性第一次定档 宠={} 洛克玩法={} 摇中={}（同一只同一侧以后照旧回到这一枚）", new Object[]{slug, rocoSide, picked});
      } catch (Throwable var7) {
      }

   }

   private static String bare(String a) {
      return a.startsWith("h:") ? a.substring(2) : a;
   }

   private static Map<String, Row> table() {
      Map<String, Row> m = table;
      if (m != null) {
         return m;
      } else {
         synchronized(RocoAbilityMap.class) {
            if (table != null) {
               return table;
            } else {
               table = load();
               return table;
            }
         }
      }
   }

   private static Map<String, Row> load() {
      Map<String, Row> out = new HashMap();

      try {
         ModContainer mc = (ModContainer)FabricLoader.getInstance().getModContainer("rocomon").orElse(null);
         Path p = mc == null ? null : (Path)mc.findPath("data/rocomon/ability_pairs.json").orElse(null);
         if (p == null) {
            GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 特性映射表没找到 路径={} ⇒ 两侧都照旧交回当前那枚特性", "data/rocomon/ability_pairs.json");
            return out;
         } else {
            InputStream in = Files.newInputStream(p);

            String text;
            try {
               text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } catch (Throwable var10) {
               if (in != null) {
                  try {
                     in.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if (in != null) {
               in.close();
            }

            JsonObject root = JsonParser.parseString(text).getAsJsonObject();
            JsonObject map = root.has("map") ? root.getAsJsonObject("map") : null;
            if (map == null) {
               GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 特性映射表里没有 map 那一栏 ⇒ 交回原值");
               return out;
            } else {
               for(Map.Entry<String, JsonElement> e : map.entrySet()) {
                  JsonObject row = ((JsonElement)e.getValue()).isJsonObject() ? ((JsonElement)e.getValue()).getAsJsonObject() : null;
                  if (row != null) {
                     out.put(((String)e.getKey()).toLowerCase(), new Row(strs(row, "roco"), strs(row, "native")));
                  }
               }

               if (!loggedLoad) {
                  loggedLoad = true;
                  GlobalBattleCoreMod.LOGGER.info("[Rocomon] 特性映射表已载入 行数={} 路径={}", out.size(), "data/rocomon/ability_pairs.json");
               }

               return out;
            }
         }
      } catch (Throwable t) {
         GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 特性映射表读失败 {} ⇒ 两侧都照旧交回当前那枚特性", String.valueOf(t));
         return Collections.emptyMap();
      }
   }

   private static String[] strs(JsonObject row, String key) {
      if (row.has(key) && row.get(key).isJsonArray()) {
         JsonArray a = row.getAsJsonArray(key);
         String[] out = new String[a.size()];

         for(int i = 0; i < a.size(); ++i) {
            out[i] = a.get(i).getAsString();
         }

         return out;
      } else {
         return new String[0];
      }
   }

   private static Map<String, String> sides() {
      Map<String, String> m = sides;
      if (m != null) {
         return m;
      } else {
         synchronized(RocoAbilityMap.class) {
            if (sides == null) {
               sides = loadSides();
            }

            return sides;
         }
      }
   }

   private static Map<String, String> loadSides() {
      Map<String, String> out = new HashMap();

      try {
         ModContainer mc = (ModContainer)FabricLoader.getInstance().getModContainer("rocomon").orElse(null);
         Path p = mc == null ? null : (Path)mc.findPath("data/rocomon/ability_sides.json").orElse(null);
         if (p == null) {
            GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 特性归栏表没找到 路径={} ⇒ 那一族的名字照旧露着（效果仍被 187/188 空转）", "data/rocomon/ability_sides.json");
            return out;
         } else {
            InputStream in = Files.newInputStream(p);

            String text;
            try {
               text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } catch (Throwable var9) {
               if (in != null) {
                  try {
                     in.close();
                  } catch (Throwable var8) {
                     var9.addSuppressed(var8);
                  }
               }

               throw var9;
            }

            if (in != null) {
               in.close();
            }

            JsonObject root = JsonParser.parseString(text).getAsJsonObject();
            JsonObject map = root.has("family") ? root.getAsJsonObject("family") : null;
            if (map == null) {
               GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 特性归栏表里没有 family 那一栏 ⇒ 一条都不归栏");
               return out;
            } else {
               for(Map.Entry<String, JsonElement> e : map.entrySet()) {
                  out.put(((String)e.getKey()).toLowerCase(), ((JsonElement)e.getValue()).getAsString());
               }

               if (!sidesLogged) {
                  sidesLogged = true;
                  GlobalBattleCoreMod.LOGGER.info("[Rocomon] 特性归栏表已载入 条数={} 路径={}", out.size(), "data/rocomon/ability_sides.json");
               }

               return out;
            }
         }
      } catch (Throwable t) {
         GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 特性归栏表读失败 {} ⇒ 一条都不归栏", String.valueOf(t));
         return Collections.emptyMap();
      }
   }

   private static final class Row {
      final String[] roco;
      final String[] nativeIds;

      Row(String[] roco, String[] nativeIds) {
         this.roco = roco;
         this.nativeIds = nativeIds;
      }
   }
}
