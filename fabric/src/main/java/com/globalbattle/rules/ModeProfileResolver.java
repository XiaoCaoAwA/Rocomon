package com.globalbattle.rules;

import com.google.gson.Gson;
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
   private static final Gson GSON = new Gson();
   private static final Map<String, Profile> CACHE = new ConcurrentHashMap<>();
   private ModeProfileResolver() { }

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
      if(abilities.isEmpty()) abilities=raw(id,mode==Mode.ROCO?Mode.POKEMON:Mode.ROCO).abilities();
      return new Profile(profile.species(),profile.mode(),profile.stats(),abilities,profile.moves(),profile.types());
   }

   private static Profile raw(String id,Mode mode) {
      String key=mode.name().toLowerCase()+":"+id;
      Profile p=CACHE.computeIfAbsent(key,ignored->load(id,mode));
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

   private static Profile load(String id, Mode mode) {
      JsonObject pack=com.globalbattle.data.ModeDataPacks.species(id,mode==Mode.ROCO);
      if(pack!=null)return fromSpecies(id,mode,pack);
      String path = "data/" + (mode == Mode.ROCO ? "rocomon" : "cobblemon") + "/species_modes/" + id + ".json";
      try (InputStream in = ModeProfileResolver.class.getClassLoader().getResourceAsStream(path)) {
         if (in == null) return empty(id, mode);
         JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
         return fromSpecies(id, mode, root);
      } catch (Throwable ignored) {
         return empty(id, mode);
      }
   }

   private static Profile fromSpecies(String id,Mode mode,JsonObject root){
      Map<String,Integer> stats=new java.util.HashMap<>();JsonObject values=root.has("baseStats")?root.getAsJsonObject("baseStats"):root.has("stats")?root.getAsJsonObject("stats"):new JsonObject();
      Map<String,String> keys=Map.of("attack","atk","defence","def","special_attack","spatk","special_defence","spdef","speed","speed","hp","hp");
      values.entrySet().forEach(e->stats.put(keys.getOrDefault(e.getKey(),e.getKey()),e.getValue().getAsInt()));
      List<String> types=new ArrayList<>();if(root.has("primaryType"))types.add(root.get("primaryType").getAsString());if(root.has("secondaryType")&&!root.get("secondaryType").isJsonNull())types.add(root.get("secondaryType").getAsString());
      List<String> moves=new ArrayList<>();for(String move:strings(root,"moves")){int split=move.indexOf(':');moves.add(split<0?move:move.substring(split+1));}
      return new Profile(id,mode,stats,strings(root,"abilities"),moves,types.isEmpty()?strings(root,"types"):types);
   }
   private static List<String> strings(JsonObject root, String key) {
      if (!root.has(key) || !root.get(key).isJsonArray()) return List.of();
      List<String> result = new ArrayList<>();
      root.getAsJsonArray(key).forEach(v -> result.add(v.getAsString()));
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



