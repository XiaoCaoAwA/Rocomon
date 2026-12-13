package com.globalbattle.client;
import com.google.gson.*;
import com.globalbattle.rules.ModeProfileResolver.Mode;
import com.globalbattle.rules.SystemSwitches;
public final class ModeEffectsClient {
 private static volatile JsonObject data=new JsonObject();
 public static void replace(String json) {try {data=JsonParser.parseString(json).getAsJsonObject();com.globalbattle.config.ModeEffectsConfig.receiveRemote(json);if(data.has("modePackPresentation"))com.globalbattle.data.ModeDataPacks.receive(data.getAsJsonObject("modePackPresentation"));}catch(RuntimeException ignored){data=new JsonObject();}}
 public static void clear(){data=new JsonObject();com.globalbattle.config.ModeEffectsConfig.clearRemote();com.globalbattle.data.ModeDataPacks.clearRemote();}
 public static JsonObject row(String kind,String id) {
  boolean battle=com.cobblemon.mod.common.client.CobblemonClient.INSTANCE.getBattle()!=null;
  String mode=(battle?SystemSwitches.rocoBattleSystem():SummaryModeDataAdapter.mode()==Mode.ROCO)?"roco":"pokemon";
  JsonObject root=data; if(!root.has(mode))return null;
  JsonObject section=root.getAsJsonObject(mode); if(!section.has(kind))return null;
  return section.getAsJsonObject(kind).has(id)?section.getAsJsonObject(kind).getAsJsonObject(id):null;
 }
 public static String text(String kind,String id,String field){
  JsonObject r=row(kind,id);if(r!=null&&r.has(field))return r.get(field).getAsString();
  boolean inBattle=com.cobblemon.mod.common.client.CobblemonClient.INSTANCE.getBattle()!=null;
  boolean roco=inBattle?SystemSwitches.rocoBattleSystem():SummaryModeDataAdapter.mode()==Mode.ROCO;
  String type=kind.equals("moves")?"move":"ability";
  String key="cobblemon."+type+"."+id+"."+(roco?"roco":"pokemon")+"."+(field.equals("name")?"name":"description");
  String value=net.minecraft.network.chat.Component.translatable(key).getString();return key.equals(value)?null:value;
 }
 public static String label(String kind,String id,String field,String fallback) {String s=text(kind,id,field);return s==null?fallback:s;}
}
