package com.globalbattle.rules;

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
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

public final class RocoNativeSides {
   private static final String PATH = "data/rocomon/native_sides.json";
   private static volatile Map<String, String> table;
   private static boolean loggedLoad;
   private static int loggedFail;

   private RocoNativeSides() {
   }

   public static String familyOf(String id) {
      if (id != null && !id.isEmpty()) {
         try {
            return (String)table().get(id.toLowerCase());
         } catch (Throwable var2) {
            return null;
         }
      } else {
         return null;
      }
   }

   public static boolean vanillaOnly(String id) {
      return familyOf(id) != null;
   }

   private static Map<String, String> table() {
      Map<String, String> m = table;
      if (m != null) {
         return m;
      } else {
         synchronized(RocoNativeSides.class) {
            if (table != null) {
               return table;
            } else {
               table = load();
               return table;
            }
         }
      }
   }

   private static Map<String, String> load() {
      Map<String, String> out = new HashMap();

      try {
         ModContainer mc = (ModContainer)FabricLoader.getInstance().getModContainer("rocomon").orElse(null);
         Path p = mc == null ? null : (Path)mc.findPath("data/rocomon/native_sides.json").orElse(null);
         if (p == null) {
            GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 原生归栏表没找到 路径={} ⇒ 三族照旧按 both 走（不挡）", "data/rocomon/native_sides.json");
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
               GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 原生归栏表里没有 family 那一栏 ⇒ 一条都不挡");
               return out;
            } else {
               for(Map.Entry<String, JsonElement> e : map.entrySet()) {
                  out.put(((String)e.getKey()).toLowerCase(), ((JsonElement)e.getValue()).getAsString());
               }

               if (!loggedLoad) {
                  loggedLoad = true;
                  GlobalBattleCoreMod.LOGGER.info("[Rocomon] 原生归栏表已载入 条数={} 路径={}", out.size(), "data/rocomon/native_sides.json");
               }

               return out;
            }
         }
      } catch (Throwable t) {
         if (loggedFail++ < 2) {
            GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 原生归栏表读失败 {} ⇒ 三族照旧按 both 走（不挡）", String.valueOf(t));
         }

         return Collections.emptyMap();
      }
   }
}
