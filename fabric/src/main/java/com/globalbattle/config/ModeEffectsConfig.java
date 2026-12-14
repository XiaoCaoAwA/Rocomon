package com.globalbattle.config;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import com.globalbattle.GlobalBattleCoreMod;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.actor.PlayerBattleActor;
import com.globalbattle.rules.ModeMovePool;
import com.cobblemon.mod.common.pokemon.Pokemon;

public final class ModeEffectsConfig {
 private static JsonObject current = new JsonObject();
 private static volatile JsonObject remote;
 private static final Map<PokemonBattle, JsonObject> battles = new WeakHashMap<>();
 private static final Set<String> STATS=Set.of("atk","def","spa","spd","spe");
 public static synchronized void reload() {
  Path p=FabricLoader.getInstance().getConfigDir().resolve("rocomon-mode-effects.json");
  try {
   if(!Files.exists(p)) Files.writeString(p,"{\"pokemon\":{\"moves\":{},\"abilities\":{}},\"roco\":{\"moves\":{},\"abilities\":{}}}");
   String text=Files.readString(p); if(text.length()>60000) throw new IllegalArgumentException("Configuration exceeds 60000 characters");
   JsonObject root=JsonParser.parseString(text).getAsJsonObject(); validate(root); current=root;
  } catch(Exception e) { GlobalBattleCoreMod.LOGGER.error("Mode effect config rejected; keeping last valid configuration",e); }
 }
 private static void number(JsonElement value,double min,double max,boolean integer) {
  if(!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) throw new IllegalArgumentException("Expected number");
  double n=value.getAsDouble(); if(!Double.isFinite(n)||n<min||n>max||(integer&&n!=Math.rint(n))) throw new IllegalArgumentException("Number out of range: "+n);
 }
 public static void validate(JsonObject root) {
  for(var mode:root.entrySet()) {
   if(!Set.of("pokemon","roco").contains(mode.getKey())) throw new IllegalArgumentException("Unknown mode: "+mode.getKey());
   for(var kind:mode.getValue().getAsJsonObject().entrySet()) {
    if(!Set.of("moves","abilities","speciesAbilities").contains(kind.getKey())) throw new IllegalArgumentException("Unknown section: "+kind.getKey());
    for(var entry:kind.getValue().getAsJsonObject().entrySet()) {
     if(!entry.getKey().matches("[a-z0-9]+")) throw new IllegalArgumentException("Invalid ID: "+entry.getKey());
     if(kind.getKey().equals("speciesAbilities")) {
      if(!entry.getValue().isJsonPrimitive()||!entry.getValue().getAsJsonPrimitive().isString()||!entry.getValue().getAsString().matches("[a-z0-9]+"))throw new IllegalArgumentException("speciesAbilities requires an ability ID");
      continue;
     }
     for(var field:entry.getValue().getAsJsonObject().entrySet()) {
      String k=field.getKey(); JsonElement v=field.getValue();
      if(kind.getKey().equals("abilities") && (k.equals("create")||k.equals("replaceEffects"))) {if(!v.isJsonPrimitive()||!v.getAsJsonPrimitive().isBoolean())throw new IllegalArgumentException("Expected boolean");}
      else if(k.equals("name")||k.equals("description")) { if(!v.isJsonPrimitive()||!v.getAsJsonPrimitive().isString()) throw new IllegalArgumentException("Expected text"); }
      else if(kind.getKey().equals("moves")&&Set.of("basePower","accuracy","priority").contains(k)) number(v,k.equals("priority")?-7:0,k.equals("basePower")?1000:k.equals("accuracy")?100:7,true);
      else if(k.equals("powerMultiplier")) number(v,0.01,10,false);
      else if(k.equals("effects")) {
       JsonObject events=v.getAsJsonObject();
       for(var event:events.entrySet()) {
        Set<String> allowed=kind.getKey().equals("moves")?Set.of("onHit","onAfterMoveSecondarySelf"):Set.of("onStart","onResidual","onDamagingHit","onAfterMoveSecondarySelf");
        if(!allowed.contains(event.getKey())) throw new IllegalArgumentException("Unsupported event: "+event.getKey());
        if(event.getValue().getAsJsonArray().size()>16) throw new IllegalArgumentException("Too many actions");
        for(JsonElement action:event.getValue().getAsJsonArray()) {
         JsonObject a=action.getAsJsonObject(); String type=a.get("type").getAsString();
         if(!Set.of("rocoBoost","heal","drain").contains(type)) throw new IllegalArgumentException("Unsupported action: "+type);
         for(String key:a.keySet()) if(!Set.of("type","target",type.equals("rocoBoost")?"stats":"percent").contains(key)) throw new IllegalArgumentException("Unknown action field: "+key);
         if(a.has("target")&&!Set.of("self","target").contains(a.get("target").getAsString())) throw new IllegalArgumentException("Invalid target");
         if(type.equals("rocoBoost")) for(var stat:a.getAsJsonObject("stats").entrySet()) {if(!STATS.contains(stat.getKey())) throw new IllegalArgumentException("Invalid stat"); number(stat.getValue(),-99,99,true);}
         else number(a.get("percent"),0,100,false);
        }
       }
      } else throw new IllegalArgumentException("Unsupported field: "+kind.getKey()+"."+k);
     }
    }
   }
  }
 }
 public static void receiveRemote(String json){remote=JsonParser.parseString(json).getAsJsonObject();}
 public static void clearRemote(){remote=null;}
 private static JsonObject activeConfig(){JsonObject r=remote;return r!=null&&!Thread.currentThread().getName().equals("Server thread")?r:current;}
 public static synchronized String assignment(String species,boolean roco) {
  return assignment(activeConfig(),species,roco);
 }
 public static String assignment(JsonObject root,String species,boolean roco) {
  String key=roco?"roco":"pokemon";if(!root.has(key))return null;
  JsonObject section=root.getAsJsonObject(key);if(!section.has("speciesAbilities"))return null;
  JsonObject rows=section.getAsJsonObject("speciesAbilities");return rows.has(species)?rows.get(species).getAsString():null;
 }
 public static synchronized boolean isCreated(String id){
  JsonObject root=activeConfig();for(String mode:new String[]{"pokemon","roco"}){
   if(!root.has(mode))continue;JsonObject section=root.getAsJsonObject(mode);if(!section.has("abilities"))continue;
   JsonObject rows=section.getAsJsonObject("abilities");if(rows.has(id)){JsonObject r=rows.getAsJsonObject(id);if(r.has("create")&&r.get("create").getAsBoolean())return true;}
  }return false;
 }
 public static JsonObject effective(JsonObject input,JsonObject defaults) {
  JsonObject root=input.deepCopy();
  for(String mode:new String[]{"pokemon","roco"})if(!root.has(mode))root.add(mode,new JsonObject());
  JsonObject pm=root.getAsJsonObject("pokemon"),rc=root.getAsJsonObject("roco");
  if(!pm.has("abilities"))pm.add("abilities",new JsonObject());
  JsonArray fallback=new JsonArray();java.util.Set<String> used=new java.util.HashSet<>();
  java.util.Set<String> species=new java.util.HashSet<>(defaults.getAsJsonObject("roco").keySet());
  if(rc.has("speciesAbilities"))species.addAll(rc.getAsJsonObject("speciesAbilities").keySet());
  for(String id:species){
   String own=assignment(root,id,false);
   JsonArray nativeIds=defaults.getAsJsonObject("pokemon").has(id)?defaults.getAsJsonObject("pokemon").getAsJsonArray(id):new JsonArray();
   if(own!=null||!nativeIds.isEmpty())continue;
   String other=assignment(root,id,true);
   JsonArray rocoIds=defaults.getAsJsonObject("roco").has(id)?defaults.getAsJsonObject("roco").getAsJsonArray(id):new JsonArray();
   java.util.List<String> ids=new java.util.ArrayList<>();if(other!=null)ids.add(other);else for(JsonElement v:rocoIds)ids.add(v.getAsString());
   for(String ability:ids)if(used.add(ability)){
    fallback.add(ability);
    if(rc.has("abilities")&&rc.getAsJsonObject("abilities").has(ability)&&!pm.getAsJsonObject("abilities").has(ability))pm.getAsJsonObject("abilities").add(ability,rc.getAsJsonObject("abilities").get(ability).deepCopy());
   }
  }
  pm.add("fallbackAbilities",fallback);return root;
 }
 private static JsonObject effectiveCurrent(){
  try(var in=ModeEffectsConfig.class.getClassLoader().getResourceAsStream("data/rocomon/species-abilities-by-mode.json")){
   if(in!=null)return effective(current,JsonParser.parseReader(new java.io.InputStreamReader(in,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject());
  }catch(Exception e){GlobalBattleCoreMod.LOGGER.error("Cannot load fallback abilities",e);}
  return current.deepCopy();
 }
 public static synchronized String fullSnapshot(PokemonBattle battle) {JsonObject out=(battle==null?effectiveCurrent():battles.computeIfAbsent(battle,b->effectiveCurrent())).deepCopy();out.add("modePackPresentation",com.globalbattle.data.ModeDataPacks.presentation());return out.toString();}
 // Use the real Pokemon's unlocks and the battle copy's UUID. Showdown filters
 // the current four slots on use, after any temporary move replacements.
 static void addLoadout(JsonObject players, JsonObject pools, Pokemon original, Pokemon effected, boolean player) {
  if(effected==null || !ModeMovePool.managed(original))return;
  String uuid=effected.getUuid().toString();
  if(player)players.addProperty(uuid,true);
  JsonArray unlocked=new JsonArray();
  for(var move:ModeMovePool.unlocked(original,true))unlocked.add(move.getName());
  pools.add(uuid,unlocked);
 }
 public static synchronized String snapshot(PokemonBattle battle,boolean roco) { JsonObject root=JsonParser.parseString(fullSnapshot(battle)).getAsJsonObject(); String key=roco?"roco":"pokemon";JsonObject section=root.has(key)?root.getAsJsonObject(key).deepCopy():new JsonObject();
  try(var in=ModeEffectsConfig.class.getClassLoader().getResourceAsStream("data/rocomon/species-types-by-mode.json")) {
   if(in!=null) section.add("speciesTypes",JsonParser.parseReader(new java.io.InputStreamReader(in,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject().get(key));
  }catch(Exception e){GlobalBattleCoreMod.LOGGER.error("Cannot load battle species types",e);}
  JsonObject pack=com.globalbattle.data.ModeDataPacks.mode(roco);section.add("namespaceData",pack);
  // Showdown may send the species before the form even for profiles named in reverse.
  if (roco) for (String kind : new String[]{"species", "species_modes"}) {
   JsonObject rows = pack.getAsJsonObject(kind);
   if (rows != null && rows.has("guoshilifangren") && !rows.has("lifangrenguoshi"))
    rows.add("lifangrenguoshi", rows.get("guoshilifangren"));
   if (rows != null && rows.has("shuilingxueyingwawa") && !rows.has("xueyingwawashuiling"))
    rows.add("xueyingwawashuiling", rows.get("shuilingxueyingwawa"));
  }
  JsonObject types=section.has("speciesTypes")?section.getAsJsonObject("speciesTypes"):new JsonObject();
  // Last typed row wins. In Roco mode the datapack species override takes
  // priority over species_modes, as it does in ModeDataPacks.species().
  var order=roco ? List.of("species_modes","species") : List.of("species","species_modes");
  for (String kind:order) if (pack.has(kind)) for (var entry:pack.getAsJsonObject(kind).entrySet()) {
   JsonObject species=entry.getValue().getAsJsonObject();
   JsonArray list=new JsonArray();
   if (species.has("types") && !(roco && species.has("primaryType"))) list=species.getAsJsonArray("types");
   else {
    if (species.has("primaryType")) list.add(species.get("primaryType"));
    if (species.has("secondaryType") && !species.get("secondaryType").isJsonNull()) list.add(species.get("secondaryType"));
   }
   if (!list.isEmpty()) types.add(entry.getKey(),list);
  }
  section.add("speciesTypes",types);
  if(battle!=null) com.globalbattle.battle.PollutionBattle.snapshot(battle,section);
  if(roco && battle!=null){
   JsonObject playerLoadouts=new JsonObject(), copyPools=new JsonObject(), bloodTypes=new JsonObject();
   for(var side:battle.getSides())for(var actor:side.getActors()){
    for(var bp:actor.getPokemonList()){
     if (bp!=null && bp.getEffectedPokemon()!=null && bp.getOriginalPokemon()!=null)
      bloodTypes.addProperty(bp.getEffectedPokemon().getUuid().toString(),com.globalbattle.rules.Bloodline.of(bp.getOriginalPokemon()).type());
     if(bp!=null)addLoadout(playerLoadouts,copyPools,bp.getOriginalPokemon(),bp.getEffectedPokemon(),actor instanceof PlayerBattleActor);
    }
   }
   section.add("playerLoadouts",playerLoadouts);
   section.add("bloodTypes",bloodTypes);
   section.add("copyPools",copyPools);
  }
  if(!roco && battle!=null){
   JsonObject hidden=new JsonObject();
   for(var side:battle.getSides())for(var actor:side.getActors())for(var bp:actor.getPokemonList()){
    var p=bp.getOriginalPokemon();
    if(p==null)continue;
    String id=com.globalbattle.rules.Bloodline.of(p).move();
    if(com.globalbattle.rules.Bloodline.exclusive(p,id)){
     hidden.addProperty(p.getUuid().toString(),id);
     if(bp.getEffectedPokemon()!=null)hidden.addProperty(bp.getEffectedPokemon().getUuid().toString(),id);
    }
   }
   section.add("bloodlineHidden",hidden);
  }
  return section.toString(); }
}
