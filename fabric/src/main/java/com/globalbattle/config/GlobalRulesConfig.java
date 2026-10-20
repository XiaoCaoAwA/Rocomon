package com.globalbattle.config;

import com.globalbattle.GlobalBattleCoreMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.PushbackReader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;

public class GlobalRulesConfig {
   public boolean enabled = true;
   public String logLevel = "normal";
   public TurnCap turnCap = new TurnCap();
   public List<String> bannedMoves = new ArrayList();
   public List<MemoryRule> memoryRules = new ArrayList();
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().disableHtmlEscaping().create();
   public static final GlobalRulesConfig DEFAULTS = new GlobalRulesConfig();
   private static volatile GlobalRulesConfig CURRENT;

   public static GlobalRulesConfig current() {
      GlobalRulesConfig c = CURRENT;
      return c == null ? DEFAULTS : c;
   }

   public static Path configPath() {
      return FabricLoader.getInstance().getConfigDir().resolve("globalbattle.json");
   }

   public static void reloadFromDisk() {
      Path p = configPath();

      try {
         if (!Files.exists(p, new LinkOption[0])) {
            Files.createDirectories(p.getParent());
            Writer w = Files.newBufferedWriter(p, StandardCharsets.UTF_8);

            try {
               GSON.toJson(DEFAULTS, w);
            } catch (Throwable var6) {
               if (w != null) {
                  try {
                     w.close();
                  } catch (Throwable var5) {
                     var6.addSuppressed(var5);
                  }
               }

               throw var6;
            }

            if (w != null) {
               w.close();
            }

            GlobalBattleCoreMod.LOGGER.info("[GlobalBattle] 已生成默认配置: {}", p);
            CURRENT = DEFAULTS;
         } else {
            PushbackReader r = new PushbackReader(Files.newBufferedReader(p, StandardCharsets.UTF_8), 1);

            label76: {
               label95: {
                  try {
                     int first = r.read();
                     if (first == -1) {
                        GlobalBattleCoreMod.LOGGER.warn("[GlobalBattle] 配置文件为空,使用默认。");
                        CURRENT = DEFAULTS;
                        break label76;
                     }

                     if (first != 65279) {
                        r.unread(first);
                     }

                     GlobalRulesConfig c = (GlobalRulesConfig)GSON.fromJson(r, GlobalRulesConfig.class);
                     if (c != null) {
                        c.fillDefaults();
                        CURRENT = c;
                        GlobalBattleCoreMod.LOGGER.info("[GlobalBattle] 配置已加载: {} ({} 条记忆规则, {} 禁用技能)", new Object[]{p, c.memoryRules.size(), c.bannedMoves.size()});
                        break label95;
                     }

                     GlobalBattleCoreMod.LOGGER.warn("[GlobalBattle] 配置为空,使用默认。");
                     CURRENT = DEFAULTS;
                  } catch (Throwable var7) {
                     try {
                        r.close();
                     } catch (Throwable var4) {
                        var7.addSuppressed(var4);
                     }

                     throw var7;
                  }

                  r.close();
                  return;
               }

               r.close();
               return;
            }

            r.close();
            return;
         }
      } catch (IOException | RuntimeException var8) {
         GlobalBattleCoreMod.LOGGER.warn("[GlobalBattle] 读取配置失败,使用默认配置: {}", ((Exception)var8).toString());
         CURRENT = DEFAULTS;
      }

   }

   private void fillDefaults() {
      if (this.turnCap == null) {
         this.turnCap = new TurnCap();
      }

      if (this.bannedMoves == null) {
         this.bannedMoves = new ArrayList();
      }

      if (this.memoryRules == null) {
         this.memoryRules = new ArrayList();
      }

   }

   public boolean isBanned(String moveId) {
      if (moveId != null && !this.bannedMoves.isEmpty()) {
         String m = moveId.toLowerCase(Locale.ROOT);

         for(String b : this.bannedMoves) {
            if (b != null && b.equalsIgnoreCase(m)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   static {
      CURRENT = DEFAULTS;
   }

   public static class MemoryRule {
      public String id;
      public When when = new When();
      public Then then = new Then();

      public static class Then {
         public double multiplyDamage = (double)1.0F;
         public String message;
      }

      public static class When {
         public String subject = "attacker";
         public List<String> opponentLastMoveType = new ArrayList();
         public List<String> myLastMoveType = new ArrayList();
         public Integer turnAtLeast;
      }
   }

   public static class TurnCap {
      public boolean enabled = false;
      public int maxTurns = 100;
   }
}
