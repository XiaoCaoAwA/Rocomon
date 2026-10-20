package com.globalbattle.settings;

import com.globalbattle.rules.SystemSwitches;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.UUID;
import net.fabricmc.loader.api.FabricLoader;

public final class PlayerModes {
   private static JsonObject data;

   private PlayerModes() {
   }

   private static Path path() {
      return FabricLoader.getInstance().getConfigDir().resolve("rocomon_player_modes.json");
   }

   private static synchronized JsonObject data() {
      if (data == null) {
         try {
            data = Files.exists(path(), new LinkOption[0]) ? JsonParser.parseString(Files.readString(path())).getAsJsonObject() : new JsonObject();
         } catch (Exception var1) {
            throw new IllegalStateException("无法读取玩家模式偏好", var1);
         }
      }

      return data;
   }

   public static boolean remembered(UUID var0) {
      JsonElement var1 = data().get(var0.toString());
      return var1 != null && (var1.isJsonPrimitive() || var1.getAsJsonObject().get("remember").getAsBoolean());
   }

   public static boolean roco(UUID var0) {
      JsonElement var1 = data().get(var0.toString());
      return var1 == null ? SystemSwitches.rocoBattleSystemLocal() : (var1.isJsonPrimitive() ? var1.getAsBoolean() : var1.getAsJsonObject().get("roco").getAsBoolean());
   }

   public static synchronized void save(UUID var0, boolean var1, boolean var2) {
      JsonObject var3 = data().deepCopy();
      JsonObject var4 = new JsonObject();
      var4.addProperty("roco", var1);
      var4.addProperty("remember", var2);
      var3.add(var0.toString(), var4);

      try {
         Files.createDirectories(path().getParent());
         Files.writeString(path(), (new GsonBuilder()).setPrettyPrinting().create().toJson(var3));
         data = var3;
      } catch (Exception var6) {
         throw new IllegalStateException("无法保存玩家模式偏好", var6);
      }
   }
}
