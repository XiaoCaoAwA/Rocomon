package com.globalbattle.data;

import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.rules.SystemSwitches;
import com.globalbattle.rules.ModeProfileResolver.Mode;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

public final class RocoScripts {
   private static final String COND_DIR = "mega_showdown/showdown/conditions/";
   private static final String MOVE_DIR = "moves/";
   private static final String ABILITY_DIR = "abilities/";
   private static final String[] JAR_MOVE_DIRS = new String[]{"data/cobblemon/moves/", "data/rocomon/moves/"};
   private static final String[] JAR_ABILITY_DIRS = new String[]{"data/cobblemon/abilities/"};
   private static final String[] JAR_COND_DIRS = new String[]{"data/rocomon/mega_showdown/showdown/conditions/", "data/cobblemon/mega_showdown/showdown/conditions/"};
   private static final Pattern POLARITY = Pattern.compile("^\\s*markPolarity:\\s*\"([a-zA-Z_]+)\"", 8);
   private static final Pattern LEDGER = Pattern.compile("^\\s*rocoLedger:\\s*true", 8);
   private static final Pattern ART = Pattern.compile("^\\s*markArt:\\s*\"([a-z0-9_.:/-]+)\"", 8);
   private static final Pattern IMMUNE = Pattern.compile("^\\s*markImmuneType:\\s*\"([a-z_]+)\"", 8);
   private static final Pattern KIND = Pattern.compile("^\\s*markKind:\\s*\"([a-z_]+)\"", 8);
   private static final Pattern ENERGY = Pattern.compile("^\\s*rocoEnergy:\\s*(-?\\d+)", 8);
   private static final Pattern DEFEND = Pattern.compile("^\\s*rocoDefend:\\s*true", 8);
   private static final Pattern BATTLE_SIDE = Pattern.compile("^\\s*rocoBattleSide:\\s*\"([a-z_]+)\"", 8);
   private static final Pattern NATIVE_DESC = Pattern.compile("^\\s*rocoNativeDesc:\\s*true", 8);
   private static volatile ResourceManager stamp;
   private static final Map<String, Optional<MarkMeta>> MARKS = new ConcurrentHashMap();
   private static final Map<String, Optional<Boolean>> LEDGERS = new ConcurrentHashMap();
   private static final Map<String, Optional<MoveMeta>> MOVES = new ConcurrentHashMap();
   private static final Map<String, Optional<AbilityMeta>> ABILITIES = new ConcurrentHashMap();
   private static int logged;
   private static int refreshes;

   private RocoScripts() {
   }

   public static void refresh(ResourceManager rm) {
      if (rm != null) {
         if (rm != stamp) {
            ModeDataPacks.reload(rm);
            stamp = rm;
            MARKS.clear();
            LEDGERS.clear();
            MOVES.clear();
            ABILITIES.clear();
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 脚本索引换源（第 {} 次，资源身份 {}）：印记/招式/特性缓存清空，按 id 重读脚本", ++refreshes, System.identityHashCode(rm));
         }
      }
   }

   public static ResourceManager resources() {
      return stamp;
   }

   public static MarkMeta mark(String id) {
      if (id != null && !id.isEmpty()) {
         ResourceManager rm = stamp;
         String key = rmKey(rm, id);
         Optional<MarkMeta> hit = (Optional)MARKS.get(key);
         if (hit == null) {
            hit = Optional.ofNullable(readMark(rm, id));
            MARKS.put(key, hit);
            report(id, (MarkMeta)hit.orElse(null));
         }

         return (MarkMeta)hit.orElse(null);
      } else {
         return null;
      }
   }

   public static boolean ledger(String id) {
      if (id != null && !id.isEmpty()) {
         ResourceManager rm = stamp;
         String key = rmKey(rm, id);
         Optional<Boolean> hit = (Optional)LEDGERS.get(key);
         if (hit == null) {
            String body = script(rm, "mega_showdown/showdown/conditions/", JAR_COND_DIRS, id);
            hit = Optional.of(body != null && LEDGER.matcher(strip(body)).find());
            LEDGERS.put(key, hit);
         }

         return (Boolean)hit.get();
      } else {
         return false;
      }
   }

   public static MoveMeta move(String id) {
      return move(id, SystemSwitches.rocoBattleSystem() ? Mode.ROCO : Mode.POKEMON);
   }

   public static MoveMeta move(String id, Mode mode) {
      if (id != null && !id.isEmpty()) {
         ResourceManager rm = stamp;
         String key = rmKey(rm, id);
         Optional<MoveMeta> hit = (Optional)MOVES.get(key);
         if (hit == null) {
            hit = Optional.ofNullable(readMove(rm, id, mode));
            MOVES.put(key, hit);
         }

         return (MoveMeta)hit.orElse(null);
      } else {
         return null;
      }
   }

   public static AbilityMeta ability(String id) {
      return ability(id, SystemSwitches.rocoBattleSystem() ? Mode.ROCO : Mode.POKEMON);
   }

   public static AbilityMeta ability(String id, Mode mode) {
      if (id != null && !id.isEmpty()) {
         String key0 = id.toLowerCase(Locale.ROOT);
         ResourceManager rm = stamp;
         String key = rmKey(rm, key0);
         Optional<AbilityMeta> hit = (Optional)ABILITIES.get(key);
         if (hit == null) {
            hit = Optional.ofNullable(readAbility(rm, key0, mode));
            ABILITIES.put(key, hit);
         }

         return (AbilityMeta)hit.orElse(null);
      } else {
         return null;
      }
   }

   private static void report(String id, MarkMeta meta) {
      if (meta != null && logged < 24) {
         ++logged;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 印记入册 脚本声明 id={} 极性={} 贴图={} 类别={}", new Object[]{id, meta.polarity(), meta.art(), meta.kind()});
      }
   }

   private static String rmKey(ResourceManager rm, String id) {
      String var10000 = rm == null ? "jar" : String.valueOf(System.identityHashCode(rm));
      return var10000 + "/" + id;
   }

   private static MarkMeta readMark(ResourceManager rm, String id) {
      String body = script(rm, "mega_showdown/showdown/conditions/", JAR_COND_DIRS, id);
      if (body == null) {
         return null;
      } else {
         Matcher p = POLARITY.matcher(strip(body));
         if (!p.find()) {
            return null;
         } else {
            Matcher a = ART.matcher(strip(body));
            String art = a.find() ? a.group(1) : id;
            String code = strip(body);
            Matcher i = IMMUNE.matcher(code);
            Matcher k = KIND.matcher(code);
            return new MarkMeta(p.group(1).toLowerCase(Locale.ROOT), art, i.find() ? i.group(1).toLowerCase(Locale.ROOT) : null, k.find() ? k.group(1).toLowerCase(Locale.ROOT) : null);
         }
      }
   }

   private static MoveMeta readMove(ResourceManager rm, String id, Mode mode) {
      String body = script(rm, "moves/", JAR_MOVE_DIRS, id, mode);
      if (body == null) {
         return null;
      } else {
         String code = strip(body);
         Matcher e = ENERGY.matcher(code);
         int energy = e.find() ? Integer.parseInt(e.group(1)) : Integer.MIN_VALUE;
         boolean defend = DEFEND.matcher(code).find();
         Matcher s = BATTLE_SIDE.matcher(code);
         String side = s.find() ? s.group(1) : null;
         return energy == Integer.MIN_VALUE && !defend && side == null ? null : new MoveMeta(energy, defend, side);
      }
   }

   private static AbilityMeta readAbility(ResourceManager rm, String id, Mode mode) {
      String body = script(rm, "abilities/", JAR_ABILITY_DIRS, id, mode);
      if (body == null) {
         return null;
      } else {
         String code = strip(body);
         Matcher s = BATTLE_SIDE.matcher(code);
         String side = s.find() ? s.group(1) : null;
         boolean nativeDesc = NATIVE_DESC.matcher(code).find();
         return side == null && !nativeDesc ? null : new AbilityMeta(side, nativeDesc);
      }
   }

   private static String script(ResourceManager rm, String dir, String[] jarDirs, String id, Mode selectedMode) {
      if (dir.equals("moves/") || dir.equals("abilities/")) {
         String kind = dir.substring(0, dir.length() - 1);
         var data = ModeDataPacks.mode(selectedMode == Mode.ROCO);
         if (data.has(kind) && data.getAsJsonObject(kind).has(id)) return data.getAsJsonObject(kind).get(id).getAsString();
         String canonical = jarScript(new String[]{"data/" + (selectedMode == Mode.ROCO ? "rocomon" : "cobblemon") + "/" + dir}, id);
         if (canonical != null) return canonical;
      }
      String mode = selectedMode == Mode.ROCO ? "roco" : "pokemon";
      String modePath = "data/rocomon/modes/" + mode + "/" + dir;
      String modeBody = rm == null ? null : firstScript(rm, modePath, id);
      if (modeBody == null) modeBody = jarScript(new String[]{modePath}, id);
      if (modeBody != null) return modeBody;
      if (selectedMode == Mode.ROCO) return script(rm, dir, jarDirs, id, Mode.POKEMON);
      String body = rm == null ? null : firstScript(rm, dir, id);
      return body != null ? body : jarScript(jarDirs, id);
   }

   private static String script(ResourceManager rm, String dir, String[] jarDirs, String id) {
      return script(rm, dir, jarDirs, id, SystemSwitches.rocoBattleSystem() ? Mode.ROCO : Mode.POKEMON);
   }

   private static String jarScript(String[] dirs, String id) {
      ModContainer self = (ModContainer)FabricLoader.getInstance().getModContainer("rocomon").orElse(null);
      if (self == null) {
         return null;
      } else {
         for(String dir : dirs) {
            Optional<Path> file = self.findPath(dir + id + ".js");
            if (!file.isEmpty()) {
               try {
                  InputStream in = Files.newInputStream((Path)file.get());

                  String var9;
                  try {
                     var9 = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                  } catch (Throwable var12) {
                     if (in != null) {
                        try {
                           in.close();
                        } catch (Throwable var11) {
                           var12.addSuppressed(var11);
                        }
                     }

                     throw var12;
                  }

                  if (in != null) {
                     in.close();
                  }

                  return var9;
               } catch (Exception var13) {
               }
            }
         }

         return null;
      }
   }

   private static String firstScript(ResourceManager rm, String dir, String id) {
      for(String ns : rm.getNamespaces()) {
         Optional<Resource> r = rm.getResource(ResourceLocation.fromNamespaceAndPath(ns, dir + id + ".js"));
         if (!r.isEmpty()) {
            try {
               InputStream in = ((Resource)r.get()).open();

               String var7;
               label51: {
                  try {
                     if (in != null) {
                        var7 = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                        break label51;
                     }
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
                  continue;
               }

               if (in != null) {
                  in.close();
               }

               return var7;
            } catch (Exception var11) {
            }
         }
      }

      return null;
   }

   private static String strip(String js) {
      return js.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("(?m)//[^\n]*$", "");
   }

   public static record MarkMeta(String polarity, String art, String immuneType, String kind) {
   }

   public static record MoveMeta(int energy, boolean defend, String side) {
      public static final int NONE = Integer.MIN_VALUE;

      public boolean rocoOnly() {
         return "roco".equals(this.side);
      }

      public boolean vanillaOnly() {
         return "vanilla".equals(this.side);
      }
   }

   public static record AbilityMeta(String side, boolean nativeDesc) {
      public boolean rocoOnly() {
         return "roco".equals(this.side);
      }

      public boolean vanillaOnly() {
         return "vanilla".equals(this.side);
      }
   }
}

