package com.globalbattle.rules;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ModeProfileResolver {
   public enum Mode { POKEMON, ROCO }
   public record Profile(String species, Mode mode, Map<String, Integer> stats, List<String> abilities, List<String> moves, List<String> types) { }
   private record Entry(Profile profile, MoveRules rules) {}
   private static final Map<String, Entry> CACHE = new ConcurrentHashMap<>();
   // Preserve acquisition requirements that the summary's flat list of IDs omits.
   record MoveRules(boolean declared, Map<String,Integer> levels, List<String> sources, List<String> stones) {}
   private static final MoveRules UNDEFINED = new MoveRules(false, Map.of(), List.of(), List.of());
   private static final java.util.concurrent.atomic.AtomicLong REVISION = new java.util.concurrent.atomic.AtomicLong();
   public static long revision() { return REVISION.get(); }
   private static Entry entry(String id, Mode mode) {
      return CACHE.computeIfAbsent(mode.name()+":"+id, ignored -> load(id, mode));
   }
   static MoveRules moveRules(String species, boolean roco) {
      return entry(normalize(species), roco ? Mode.ROCO : Mode.POKEMON).rules();
   }
   private ModeProfileResolver() { }

   /** Every bird stage uses the bare profile for winter, including legacy explicit Dong forms. */
   public static String formId(String species, String form) {
      if (form == null) return species;
      String suffix = form.toLowerCase(java.util.Locale.ROOT);
      return switch (suffix) {
         case "shuiling" -> "xueyingwawa".equals(species) ? "shuilingxueyingwawa" : species;
         case "guoshi" -> "lifangren".equals(species) ? "guoshilifangren" : species;
         case "chun", "xia", "qiu" -> "lanniao".equals(species) || "dongyuque".equals(species)
                 || "xuerongniao".equals(species) ? species + suffix : species;
         case "miaomiao", "qilihua", "youmingyan" -> "huadie".equals(species) ? species + suffix : species;
         // Pengsong and Jinshi use the base profiles of their respective v7 species.
         case "dengyidengya", "qilaiya", "ranleya" ->
                 "yajiji1".equals(species) ? species + suffix : species;
         case "jijijiya" -> "yajiji2".equals(species) ? species + suffix : species;
         default -> species;
      };
   }

   public static Mode currentMode() {
      return SystemSwitches.rocoBattleSystem() ? Mode.ROCO : Mode.POKEMON;
   }

   public static Profile get(String species) {
      return get(species, currentMode());
   }

   public static Profile get(String species, Mode mode) {
      String id = normalize(species);
      if (id.isEmpty()) return empty(id, mode);
      Profile profile=raw(id,mode);
      List<String> abilities=profile.abilities();
      if (abilities.isEmpty()) {
         // Guoshi gains Harvest only in Roco mode. Its existing empty native
         // ability list inherits Lifangren's native/default ability as before.
         if (mode == Mode.POKEMON && id.equals("guoshilifangren")) abilities = pokemon("lifangren").abilities();
         else abilities = raw(id, mode == Mode.ROCO ? Mode.POKEMON : Mode.ROCO).abilities();
      }
      return new Profile(profile.species(),profile.mode(),profile.stats(),abilities,profile.moves(),profile.types());
   }

   private static Profile raw(String id,Mode mode) {
      Profile p=entry(id,mode).profile();
      String ability=com.globalbattle.config.ModeEffectsConfig.assignment(id,mode==Mode.ROCO);
      return ability==null?p:new Profile(p.species(),p.mode(),p.stats(),List.of(ability),p.moves(),p.types());
   }

   public static Profile pokemon(String species) { return get(species, Mode.POKEMON); }

   public static Profile roco(String species) { return get(species, Mode.ROCO); }

   public static Profile[] both(String species) {
      return new Profile[]{pokemon(species), roco(species)};
   }

   public static void clear() {
      CACHE.clear();
      REVISION.incrementAndGet();
   }

   public static int stat(String species, String stat, int fallback) {
      Integer value = get(species).stats().get(stat.toLowerCase());
      return value == null ? fallback : value;
   }

   public static List<String> moves(String species) {
      return get(species).moves();
   }

   public static List<String> types(String species) { return get(species).types(); }

   public static List<String> abilities(String species) {
      return get(species).abilities();
   }

   private static Entry load(String id, Mode mode) {
      JsonObject pack=com.globalbattle.data.ModeDataPacks.species(id,mode==Mode.ROCO);
      if(pack!=null)return fromSpecies(id,mode,pack);
      String path = "data/" + (mode == Mode.ROCO ? "rocomon" : "cobblemon") + "/species_modes/" + id + ".json";
      try (InputStream in = ModeProfileResolver.class.getClassLoader().getResourceAsStream(path)) {
         if (in == null) return new Entry(empty(id, mode), UNDEFINED);
         JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
         return fromSpecies(id, mode, root);
      } catch (Throwable ignored) {
         return new Entry(empty(id, mode), UNDEFINED);
      }
   }

   private static Entry fromSpecies(String id,Mode mode,JsonObject root){
      Map<String,Integer> stats=new java.util.HashMap<>();JsonObject values=root.has("baseStats")?root.getAsJsonObject("baseStats"):root.has("stats")?root.getAsJsonObject("stats"):new JsonObject();
      Map<String,String> keys=Map.of("attack","atk","defence","def","special_attack","spatk","special_defence","spdef","speed","speed","hp","hp");
      values.entrySet().forEach(e->stats.put(keys.getOrDefault(e.getKey(),e.getKey()),e.getValue().getAsInt()));
      List<String> types=new ArrayList<>();if(root.has("primaryType"))types.add(root.get("primaryType").getAsString());if(root.has("secondaryType")&&!root.get("secondaryType").isJsonNull())types.add(root.get("secondaryType").getAsString());
      List<String> moves=new ArrayList<>();
      Map<String,Integer> levels = new java.util.LinkedHashMap<>();
      List<String> sources = strings(root, "moves");
      for (String entry : sources) {
         int split = entry.indexOf(':');
         String move = entry.substring(split + 1);
         moves.add(move);
         // Unprefixed entries inherit the actual form's learnset. TM, tutor and
         // egg entries require evidence of learning (equipped or on the bench).
         int level = 0;
         if (split >= 0) {
            String source = entry.substring(0, split);
            if (source.chars().allMatch(Character::isDigit) && !source.isEmpty()) level = Integer.parseInt(source);
            else if (!source.equals("evolution")) level = Integer.MAX_VALUE;
         }
         levels.merge(move, level, Math::min);
      }
      var rules = new MoveRules(root.has("moves") && root.get("moves").isJsonArray(),
              Collections.unmodifiableMap(levels), sources, strings(root, "skillStoneMoves"));
      var profile = new Profile(id,mode,stats,strings(root,"abilities"),List.copyOf(moves),types.isEmpty()?strings(root,"types"):types);
      return new Entry(profile, rules);
   }
   private static List<String> strings(JsonObject root, String key) {
      if (!root.has(key) || !root.get(key).isJsonArray()) return List.of();
      List<String> result = new ArrayList<>();
      root.getAsJsonArray(key).forEach(v -> {
         if (v.isJsonPrimitive() && v.getAsJsonPrimitive().isString()) result.add(v.getAsString());
      });
      return Collections.unmodifiableList(result);
   }

   private static Profile empty(String id, Mode mode) {
      return new Profile(id, mode, Map.of(), List.of(), List.of(), List.of());
   }

   private static String normalize(String species) {
      if (species == null) return "";
      int colon = species.indexOf(':');
      return (colon >= 0 ? species.substring(colon + 1) : species).toLowerCase().trim();
   }
}



