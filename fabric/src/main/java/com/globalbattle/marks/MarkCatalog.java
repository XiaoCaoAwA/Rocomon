package com.globalbattle.marks;

import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.pokemon.Species;
import com.globalbattle.data.RocoScripts;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;

public final class MarkCatalog {
   private static final Map<String, Entry> BUILTIN = new LinkedHashMap();
   static final String[] SIDE_KEYS;

   private static void put(String id, Polarity p, String texture) {
      put(id, p, texture, MarkCatalog.Kind.MARK);
   }

   private static void put(String id, Polarity p, String texture, Kind kind) {
      BUILTIN.put(id, new Entry(p, texture, kind));
   }

   private MarkCatalog() {
   }

   private static Entry entry(String id) {
      if (id != null && !id.isEmpty()) {
         RocoScripts.MarkMeta meta = RocoScripts.mark(id);
         if (meta == null) {
            return (Entry)BUILTIN.get(id);
         } else {
            Polarity p = polarityOfWord(meta.polarity());
            return new Entry(p, meta.art() != null && !meta.art().isEmpty() ? meta.art() : id, kindOfWord(meta.kind()));
         }
      } else {
         return null;
      }
   }

   private static Kind kindOfWord(String word) {
      if (word == null) {
         return MarkCatalog.Kind.MARK;
      } else {
         switch (word.toLowerCase(Locale.ROOT)) {
            case "debuff" -> {
               return MarkCatalog.Kind.DEBUFF;
            }
            case "buff" -> {
               return MarkCatalog.Kind.BUFF;
            }
            case "ability" -> {
               return MarkCatalog.Kind.ABILITY;
            }
            default -> {
               return MarkCatalog.Kind.MARK;
            }
         }
      }
   }

   private static Polarity polarityOfWord(String word) {
      if (word == null) {
         return MarkCatalog.Polarity.NEUTRAL;
      } else {
         switch (word.toLowerCase(Locale.ROOT)) {
            case "positive" -> {
               return MarkCatalog.Polarity.POSITIVE;
            }
            case "negative" -> {
               return MarkCatalog.Polarity.NEGATIVE;
            }
            default -> {
               return MarkCatalog.Polarity.NEUTRAL;
            }
         }
      }
   }

   public static boolean tracks(String id) {
      return entry(id) != null;
   }

   /** The engine also reports one-shot effects for the combat log. These
    * must not occupy a HUD cell or expose move-specific counters to rivals. */
   public static boolean includeInSnapshot(String id, int value) {
      return switch (id) {
         case "wingcount", "instantcharge", "huadiweilao", "jiewang", "rumeng",
               "pofang", "combodouble", "chongzu" -> false;
         case "reshenbase" -> value == 2;
         case "reshen" -> value == 4;
         default -> true; // includes the non-visual moonhidden and freezeline metadata
      };
   }

   public static boolean showChip(String id, int value) {
      return !"moonhidden".equals(id) && !"freezeline".equals(id) && includeInSnapshot(id, value);
   }

   public static boolean isMarkBroadcast(Component message) {
      if (message != null) {
         ComponentContents var2 = message.getContents();
         if (var2 instanceof TranslatableContents) {
            TranslatableContents tc = (TranslatableContents)var2;
            String var10 = tc.getKey();

            for(String prefix : SIDE_KEYS) {
               if (var10.startsWith(prefix)) {
                  String tail = var10.substring(prefix.length());
                  int dot = tail.indexOf(46);
                  if (dot < 0) {
                     return false;
                  }

                  String id = tail.substring(dot + 1);
                  return tracks(id) || RocoScripts.ledger(id)
                          || ("immortalwait".equals(id) && com.globalbattle.rules.SystemSwitches.rocoBattleSystem());
               }
            }

            return false;
         }
      }

      return false;
   }

   public static Polarity polarityOf(String id) {
      Entry e = entry(id);
      return e == null ? MarkCatalog.Polarity.NEUTRAL : e.polarity();
   }

   public static Kind kindOf(String id) {
      Entry e = entry(id);
      return e == null ? null : e.kind();
   }

   public static String immuneTypeOf(String markId) {
      RocoScripts.MarkMeta meta = RocoScripts.mark(markId);
      return meta == null ? null : meta.immuneType();
   }

   public static boolean immuneOnField(String markId, Species species) {
      String want = immuneTypeOf(markId);
      if (want != null && !want.isEmpty() && species != null) {
         String twin = want.startsWith("roco") ? want.substring(4) : want;

         for(ElementalType type : species.getTypes()) {
            if (type != null) {
               String id = type.getShowdownId();
               if (want.equalsIgnoreCase(id) || twin.equalsIgnoreCase(id)) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static String textureOf(String id) {
      Entry e = entry(id);
      return e == null ? null : e.texture();
   }

   public static ResourceLocation art(String id, String fallbackNamespace, String directory) {
      String texture = textureOf(id);
      if (texture == null) {
         return null;
      } else {
         try {
            return texture.indexOf(58) >= 0 ? ResourceLocation.parse(texture.endsWith(".png") ? texture : texture + ".png") : ResourceLocation.fromNamespaceAndPath(fallbackNamespace, directory + texture + ".png");
         } catch (RuntimeException var5) {
            return null;
         }
      }
   }

   public static int polarityIndex(Polarity p) {
      return p == null ? 2 : p.ordinal();
   }

   public static Polarity polarityAt(int index) {
      Polarity[] v = MarkCatalog.Polarity.values();
      return index >= 0 && index < v.length ? v[index] : MarkCatalog.Polarity.NEUTRAL;
   }

   static {
      put("attackmark", MarkCatalog.Polarity.POSITIVE, "attackmark");
      put("buildupmark", MarkCatalog.Polarity.POSITIVE, "buildupmark");
      put("chargemark", MarkCatalog.Polarity.POSITIVE, "chargemark");
      put("dragonbitemark", MarkCatalog.Polarity.POSITIVE, "dragonbitemark");
      put("fengxianmark", MarkCatalog.Polarity.POSITIVE, "fengxianmark");
      put("photosynthesismark", MarkCatalog.Polarity.POSITIVE, "photosynthesismark");
      put("partnermark", MarkCatalog.Polarity.POSITIVE, "partnermark", MarkCatalog.Kind.ABILITY);
      put("keqiu", MarkCatalog.Polarity.NEUTRAL, "keqiu", MarkCatalog.Kind.ABILITY);
      put("beimin", MarkCatalog.Polarity.POSITIVE, "beimin", MarkCatalog.Kind.ABILITY);
      put("sproutmark", MarkCatalog.Polarity.POSITIVE, "sproutmark");
      put("wetmark", MarkCatalog.Polarity.POSITIVE, "wetmark");
      put("windrisemark", MarkCatalog.Polarity.POSITIVE, "windrisemark");
      put("poisonmark", MarkCatalog.Polarity.NEGATIVE, "poisonmark", MarkCatalog.Kind.DEBUFF);
      put("toxicmark", MarkCatalog.Polarity.NEGATIVE, "toxicmark");
      put("burnmark", MarkCatalog.Polarity.NEGATIVE, "burnmark", MarkCatalog.Kind.DEBUFF);
      put("freezemark", MarkCatalog.Polarity.NEGATIVE, "freezemark", MarkCatalog.Kind.DEBUFF);
      put("paralyzemark", MarkCatalog.Polarity.NEGATIVE, "paralyzemark", MarkCatalog.Kind.DEBUFF);
      put("sleepmark", MarkCatalog.Polarity.NEGATIVE, "sleepmark", MarkCatalog.Kind.DEBUFF);
      put("slowingmark", MarkCatalog.Polarity.NEGATIVE, "slowingmark");
      put("starmark", MarkCatalog.Polarity.NEGATIVE, "starmark");
      put("spiritmark", MarkCatalog.Polarity.NEGATIVE, "spiritmark");
      put("suramark", MarkCatalog.Polarity.NEGATIVE, "suracemark");
      put("thornmark", MarkCatalog.Polarity.NEGATIVE, "thornmark");
      put("indictmark", MarkCatalog.Polarity.NEGATIVE, "indictmark", MarkCatalog.Kind.DEBUFF);
      put("menghua", MarkCatalog.Polarity.NEUTRAL, "menghua", MarkCatalog.Kind.DEBUFF);
      SIDE_KEYS = new String[]{"cobblemon.battle.sidestart.", "cobblemon.battle.sideend."};
   }

   public static enum Polarity {
      POSITIVE,
      NEGATIVE,
      NEUTRAL;
   }

   public static enum Kind {
      MARK,
      DEBUFF,
      BUFF,
      ABILITY;
   }

   private static final class Entry {
      private final Polarity polarity;
      private final String texture;
      private final Kind kind;

      Entry(Polarity polarity, String texture, Kind kind) {
         this.polarity = polarity;
         this.texture = texture;
         this.kind = kind;
      }

      Polarity polarity() {
         return this.polarity;
      }

      String texture() {
         return this.texture;
      }

      Kind kind() {
         return this.kind;
      }
   }
}
