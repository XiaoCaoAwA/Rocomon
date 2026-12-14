package com.globalbattle.data;
import com.google.gson.*;
import net.minecraft.server.packs.resources.ResourceManager;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
public final class ModeDataPacks {
 private static volatile Map<String,JsonObject> modes=Map.of();
 public static synchronized void reload(ResourceManager rm){
  Map<String,JsonObject> next=new HashMap<>();
  for(String ns:new String[]{"cobblemon","rocomon"}){
   JsonObject mode=new JsonObject();
   for(String kind:new String[]{"moves","abilities","species","species_modes"}){
    JsonObject entries=new JsonObject();
    for(var e:rm.listResources(kind,id->id.getNamespace().equals(ns)&&(id.getPath().endsWith(".js")||kind.startsWith("species")&&id.getPath().endsWith(".json"))).entrySet()){
     if(kind.equals("species")&&e.getKey().getPath().contains("/roco/")&&e.getValue().sourcePackId().contains("rocomon"))continue;
     String path=e.getKey().getPath(),id=path.substring(path.lastIndexOf('/')+1,path.lastIndexOf('.'));
     try(var in=e.getValue().open()){
      String source=new String(in.readAllBytes(),StandardCharsets.UTF_8);
      if(kind.startsWith("species"))entries.add(id,JsonParser.parseString(source));else entries.addProperty(id,source);
     }catch(Exception ex){throw new IllegalArgumentException("Invalid mode data "+e.getKey(),ex);}
    }mode.add(kind,entries);
   }if(ns.equals("rocomon"))mode.add("bloodlineTypes",com.globalbattle.rules.Bloodline.index(mode.getAsJsonObject("moves")));next.put(ns,mode);
  }modes=Map.copyOf(next);com.globalbattle.rules.ModeProfileResolver.clear();
 }
 public static JsonObject mode(boolean roco){JsonObject value=(remote!=null&&!Thread.currentThread().getName().equals("Server thread")?remote:modes).get(roco?"rocomon":"cobblemon");return value==null?new JsonObject():value.deepCopy();}
 public static JsonObject species(String id,boolean roco){JsonObject m=mode(roco);if(m.has("species")&&m.getAsJsonObject("species").has(id))return m.getAsJsonObject("species").getAsJsonObject(id);return m.has("species_modes")&&m.getAsJsonObject("species_modes").has(id)?m.getAsJsonObject("species_modes").getAsJsonObject(id):null;}
 public static JsonObject presentation(){
  JsonObject out=new JsonObject();Set<String> relevant=new HashSet<>();
  for(boolean roco:new boolean[]{false,true}){JsonObject data=mode(roco);if(data.has("species_modes"))relevant.addAll(data.getAsJsonObject("species_modes").keySet());}
  JsonObject rocoData=mode(true);if(rocoData.has("species"))relevant.addAll(rocoData.getAsJsonObject("species").keySet());
  for(boolean roco:new boolean[]{false,true}){JsonObject data=mode(roco),section=new JsonObject();for(String kind:new String[]{"species","species_modes"})if(data.has(kind)){
   JsonObject entries=new JsonObject();for(var entry:data.getAsJsonObject(kind).entrySet())if(relevant.contains(entry.getKey())){
    JsonObject compact=new JsonObject(),row=entry.getValue().getAsJsonObject();for(String key:new String[]{"baseStats","stats","primaryType","secondaryType","types","abilities","moves","bloodlineMoves"})if(row.has(key))compact.add(key,row.get(key));entries.add(entry.getKey(),compact);
   }section.add(kind,entries);
   }if(roco && data.has("bloodlineTypes"))section.add("bloodlineTypes",data.get("bloodlineTypes"));out.add(roco?"rocomon":"cobblemon",section);}return out;
 }
 public static Set<String> bloodlineMoves(String species,String type){
  var source=remote!=null&&!Thread.currentThread().getName().equals("Server thread")?remote:modes;
  JsonObject data=source.get("rocomon");
  if(data==null)return Set.of();
  for(String key:List.of("species_modes","species")){
   if(!data.has(key))continue;
   var row=data.getAsJsonObject(key).get(species);
   if(row==null||!row.isJsonObject())continue;
   var pools=row.getAsJsonObject().get("bloodlineMoves");
   if(pools==null||!pools.isJsonObject())continue;
   var list=pools.getAsJsonObject().get(type);
   if(list==null||!list.isJsonArray())return Set.of();
   Set<String> result=new LinkedHashSet<>();
   for(var id:list.getAsJsonArray())if(id.isJsonPrimitive()&&id.getAsJsonPrimitive().isString())result.add(id.getAsString().trim().toLowerCase(Locale.ROOT));
   return result;
  }
  return Set.of();
 }
 public static JsonObject bloodlineTypes(){
  var source=remote!=null&&!Thread.currentThread().getName().equals("Server thread")?remote:modes;
  JsonObject data=source.get("rocomon");
  return data!=null&&data.has("bloodlineTypes")?data.getAsJsonObject("bloodlineTypes"):new JsonObject();
 }
 public static void clearRemote(){remote=null;com.globalbattle.rules.ModeProfileResolver.clear();}
 public static void receive(JsonObject root){Map<String,JsonObject> next=new HashMap<>();for(String ns:root.keySet())next.put(ns,root.getAsJsonObject(ns));remote=Map.copyOf(next);com.globalbattle.rules.ModeProfileResolver.clear();}
 private static volatile Map<String,JsonObject> remote;

}
