package com.globalbattle.ban;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;

public final class RocoHeldItems {
   private static final Set<String> allowed = new HashSet();
   private static long stamp = Long.MIN_VALUE;

   private RocoHeldItems() {
   }

   public static synchronized boolean allowed(String var0) {
      Path var1 = FabricLoader.getInstance().getConfigDir().resolve("rocomon_roco_held_items.json");

      try {
         long var2 = Files.exists(var1, new LinkOption[0]) ? Files.getLastModifiedTime(var1).toMillis() : -1L;
         if (var2 != stamp) {
            HashSet var4 = new HashSet();
            if (var2 != -1L) {
               BufferedReader var5 = Files.newBufferedReader(var1);

               try {
                  JsonObject var6 = JsonParser.parseReader(var5).getAsJsonObject();

                  for(JsonElement var8 : var6.getAsJsonArray("allowedItems")) {
                     String var9 = var8.getAsString();
                     if (!var9.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")) {
                        throw new IllegalArgumentException("携带物必须填写完整注册 ID");
                     }

                     var4.add(var9);
                  }
               } catch (Throwable var11) {
                  if (var5 != null) {
                     try {
                        var5.close();
                     } catch (Throwable var10) {
                        var11.addSuppressed(var10);
                     }
                  }

                  throw var11;
               }

               if (var5 != null) {
                  var5.close();
               }
            }

            allowed.clear();
            allowed.addAll(var4);
            stamp = var2;
         }

         return allowed.contains(var0);
      } catch (Exception var12) {
         allowed.clear();
         stamp = Long.MIN_VALUE;
         return false;
      }
   }
}
