package com.globalbattle.rules;

import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.api.types.tera.TeraType;
import com.cobblemon.mod.common.api.types.tera.TeraTypes;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.Species;
import com.cobblemon.mod.common.util.MiscUtilsKt;
import com.globalbattle.GlobalBattleCoreMod;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.resources.ResourceLocation;

public final class RocoTeraMap {
   private static final String PATH = "data/rocomon/tera_native_map.json";
   private static volatile Map<String, String> raw;
   private static final Map<String, TeraType> RESOLVED = new HashMap();
   private static boolean loggedLoad;
   private static int loggedHit;
   private static final Set<String> LOGGED = new HashSet();

   private RocoTeraMap() {
   }

   public static TeraType nativeTeraFor(Pokemon mon) {
      if (mon == null) {
         return null;
      } else {
         try {
            Map<String, String> table = table();
            if (table.isEmpty()) {
               return null;
            } else {
               Species sp = mon.getSpecies();
               if (sp == null) {
                  return null;
               } else {
                  String nativeId = (String)table.get(showdownId(sp.getPrimaryType()));
                  if (nativeId == null) {
                     for(ElementalType t : sp.getTypes()) {
                        nativeId = (String)table.get(showdownId(t));
                        if (nativeId != null) {
                           break;
                        }
                     }
                  }

                  if (nativeId != null && !nativeId.isEmpty()) {
                     TeraType hit = resolved(nativeId);
                     if (hit == null) {
                        return null;
                     } else {
                        String rocoId = firstKey(table, nativeId);
                        if (rocoId != null && seen(rocoId + ">" + nativeId)) {
                           LOGGER_HIT(rocoId, nativeId, hit);
                        }

                        return hit;
                     }
                  } else {
                     return null;
                  }
               }
            }
         } catch (Throwable var6) {
            return null;
         }
      }
   }

   private static String firstKey(Map<String, String> table, String nativeId) {
      for(Map.Entry<String, String> e : table.entrySet()) {
         if (nativeId.equals(e.getValue())) {
            return (String)e.getKey();
         }
      }

      return null;
   }

   private static synchronized boolean seen(String pair) {
      if (loggedHit < 4 && !LOGGED.contains(pair)) {
         LOGGED.add(pair);
         ++loggedHit;
         return true;
      } else {
         return false;
      }
   }

   private static void LOGGER_HIT(String rocoId, String nativeId, TeraType t) {
      GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克系钛金换原生 洛克系={} 给了={} 钛金id={}", new Object[]{rocoId, nativeId, String.valueOf(t.getId())});
   }

   private static String showdownId(ElementalType t) {
      try {
         return t == null ? null : t.getShowdownId();
      } catch (Throwable var2) {
         return null;
      }
   }

   private static TeraType resolved(String nativeId) {
      synchronized(RESOLVED) {
         TeraType t = (TeraType)RESOLVED.get(nativeId);
         if (t != null) {
            return t;
         } else {
            TeraType var10000;
            try {
               ResourceLocation id = MiscUtilsKt.cobblemonResource(nativeId);
               TeraType got = TeraTypes.get(id);
               if (got != null) {
                  RESOLVED.put(nativeId, got);
               }

               var10000 = got;
            } catch (Throwable var6) {
               return null;
            }

            return var10000;
         }
      }
   }

   private static Map<String, String> table() {
      Map<String, String> m = raw;
      if (m != null) {
         return m;
      } else {
         synchronized(RocoTeraMap.class) {
            if (raw != null) {
               return raw;
            } else {
               raw = load();
               return raw;
            }
         }
      }
   }

   private static Map<String, String> load() {
      Map<String, String> out = new HashMap();

      try {
         ModContainer mc = (ModContainer)FabricLoader.getInstance().getModContainer("rocomon").orElse(null);
         Path p = mc == null ? null : (Path)mc.findPath("data/rocomon/tera_native_map.json").orElse(null);
         if (p == null) {
            GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 钛金映射表没找到 路径={} ⇒ 洛克宠的钛金属性交回原值", "data/rocomon/tera_native_map.json");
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
            JsonObject map = root.has("map") ? root.getAsJsonObject("map") : null;
            if (map == null) {
               GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 钛金映射表里没有 map 那一栏 ⇒ 交回原值");
               return out;
            } else {
               for(Map.Entry<String, JsonElement> e : map.entrySet()) {
                  if (e.getValue() != null && ((JsonElement)e.getValue()).isJsonPrimitive()) {
                     out.put(((String)e.getKey()).toLowerCase(), ((JsonElement)e.getValue()).getAsString().toLowerCase());
                  }
               }

               if (!loggedLoad) {
                  loggedLoad = true;
                  GlobalBattleCoreMod.LOGGER.info("[Rocomon] 钛金映射表已载入 行数={} 路径={}", out.size(), "data/rocomon/tera_native_map.json");
               }

               return out;
            }
         }
      } catch (Throwable t) {
         GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 钛金映射表读失败 {} ⇒ 洛克宠的钛金属性交回原值", String.valueOf(t));
         return Collections.emptyMap();
      }
   }
}
