package com.globalbattle.rules;

import com.globalbattle.settings.ModePolicy;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SystemSwitches {
   private static final Logger LOG = LoggerFactory.getLogger("rocomon");
   public static final String FILE_NAME = "rocomon_systems.json";
   public static final String VANILLA_NAMESPACE = "cobblemon";
   private static volatile boolean rocoBattle = false;
   // 两套物种都可以在野外出现；生成时使用宝可梦模式基础资料，
   // 捕获后再按查看/使用它的玩家当前模式读取对应资料。
   private static volatile boolean spawnRoco = true;
   private static volatile boolean spawnVanilla = true;
   private static volatile long stamp;
   private static volatile boolean loaded;
   private static int logged;
   private static int broken;
   private static int remoteLogged;
   private static volatile Boolean remoteRocoBattle;

   private SystemSwitches() {
   }

   public static boolean rocoBattleSystem() {
      Boolean var0 = ModePolicy.current();
      if (var0 != null) {
         return var0;
      } else if (Thread.currentThread().getName().equals("Server thread")) {
         return rocoBattleSystemLocal();
      } else {
         Boolean var1 = remoteRocoBattle;
         if (var1 != null) {
            return var1;
         } else {
            touch();
            return rocoBattle;
         }
      }
   }

   public static boolean rocoBattleSystemLocal() {
      touch();
      return rocoBattle;
   }

   public static void applyRemote(boolean var0) {
      Boolean var1 = remoteRocoBattle;
      remoteRocoBattle = var0;
      if (var1 == null || var1 != var0) ModeProfileResolver.clear();
      if ((var1 == null || var1 != var0) && remoteLogged++ < 6) {
         LOG.info("[Rocomon] 联机：战斗系统这一格交回服务端 洛克玩法={}（本机文件那份={}）", var0, rocoBattle);
      }

   }

   public static void clearRemote() {
      if (remoteRocoBattle != null) {
         remoteRocoBattle = null;
         ModeProfileResolver.clear();
         if (remoteLogged++ < 6) {
            LOG.info("[Rocomon] 联机断开：战斗系统交回本机配置 {}", describe());
         }

      }
   }

   public static boolean allowsSpawn(boolean var0) {
      touch();
      return var0 ? spawnRoco : spawnVanilla;
   }

   public static boolean spawnsRoco() {
      touch();
      return spawnRoco;
   }

   public static boolean spawnsVanilla() {
      touch();
      return spawnVanilla;
   }

   public static String describe() {
      touch();
      return "洛克玩法=" + rocoBattle + " 洛克宠刷新=" + spawnRoco + " 宝可宠刷新=" + spawnVanilla;
   }

   public static synchronized void save(boolean var0, boolean var1, boolean var2) {
      if (rocoBattle != var0) ModeProfileResolver.clear();
      rocoBattle = var0;
      spawnRoco = var1;
      spawnVanilla = var2;
      loaded = true;

      try {
         Path var3 = FabricLoader.getInstance().getConfigDir().resolve("rocomon_systems.json");
         writeBody(var3);
         stamp = Files.getLastModifiedTime(var3).toMillis();
         LOG.info("[Rocomon] 系统开关 已保存 {} {}", "rocomon_systems.json", describe());
      } catch (Throwable var4) {
         if (broken++ < 2) {
            LOG.warn("[Rocomon] 系统开关写盘失败，本端按新值继续，重启后会退回文件里那份。原因: {}", String.valueOf(var4));
         }
      }

   }

   private static void writeBody(Path var0) throws IOException {
      String var1 = "{\n  \"rocoBattleSystem\": " + rocoBattle + ",\n  \"spawnRocoPokemon\": " + spawnRoco + ",\n  \"spawnVanillaPokemon\": " + spawnVanilla + "\n}\n";
      Files.write(var0, var1.getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
   }

   private static void touch() {
      Path var0;
      long var1;
      try {
         var0 = FabricLoader.getInstance().getConfigDir().resolve("rocomon_systems.json");
         var1 = Files.exists(var0, new LinkOption[0]) ? Files.getLastModifiedTime(var0).toMillis() : 0L;
      } catch (Throwable var4) {
         if (broken++ < 2) {
            LOG.warn("[Rocomon] 系统开关读不到配置目录，按默认值放行。原因: {}", String.valueOf(var4));
         }

         return;
      }

      if (!loaded || var1 != stamp) {
         if (var1 == 0L) {
            var1 = adoptLegacyFile(var0);
         }

         stamp = var1;
         load(var0, var1);
      }
   }

   private static long adoptLegacyFile(Path var0) {
      try {
         Path var1 = FabricLoader.getInstance().getConfigDir().resolve("globalbattle_systems.json");
         if (!Files.exists(var1, new LinkOption[0])) {
            return 0L;
         } else {
            Files.copy(var1, var0);
            LOG.info("[Rocomon] 系统开关配置搬家 globalbattle_systems.json -> {} {}", "rocomon_systems.json", describe());
            return Files.getLastModifiedTime(var0).toMillis();
         }
      } catch (Throwable var2) {
         if (broken++ < 2) {
            LOG.warn("[Rocomon] 系统开关旧配置搬家失败，这一端按默认值跑（设置里点一次即可重写）。原因: {}", String.valueOf(var2));
         }

         return 0L;
      }
   }

   private static void load(Path var0, long var1) {
      try {
         if (!Files.exists(var0, new LinkOption[0])) {
            writeDefaults(var0);
            loaded = true;
            stamp = Files.getLastModifiedTime(var0).toMillis();
            if (logged++ < 3) {
               LOG.info("[Rocomon] 系统开关 首次生成默认配置 文件={} {}", var0.getFileName(), describe());
            }

            return;
         }

         JsonObject var3 = JsonParser.parseString(new String(Files.readAllBytes(var0), StandardCharsets.UTF_8)).getAsJsonObject();
         rocoBattle = bool(var3, "rocoBattleSystem", false);
         spawnRoco = bool(var3, "spawnRocoPokemon", true);
         spawnVanilla = bool(var3, "spawnVanillaPokemon", true);
         loaded = true;
         if (logged++ < 3) {
            LOG.info("[Rocomon] 系统开关 读取 {} 生效 {}", "rocomon_systems.json", describe());
         }
      } catch (Throwable var4) {
         loaded = true;
         if (broken++ < 2) {
            LOG.warn("[Rocomon] 系统开关配置解析失败，沿用上一次的值。原因: {}", String.valueOf(var4));
         }
      }

   }

   private static boolean bool(JsonObject var0, String var1, boolean var2) {
      try {
         return var0.has(var1) && !var0.get(var1).isJsonNull() ? var0.get(var1).getAsBoolean() : var2;
      } catch (Throwable var4) {
         return var2;
      }
   }

   private static void writeDefaults(Path var0) throws IOException {
      writeBody(var0);
   }
}
