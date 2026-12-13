package com.globalbattle.battle;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.globalbattle.net.*;
import java.util.*;
public final class MarkSnapshotSync {
 private static final Map<PokemonBattle,Map<String,List<BattleMarksS2CPayload.Mark>>> states=Collections.synchronizedMap(new WeakHashMap<>());
 private static int logged;
 public static boolean active(PokemonBattle battle){return states.containsKey(battle);}
 public static List<BattleMarksS2CPayload.Mark> parse(String encoded){
  List<BattleMarksS2CPayload.Mark> marks=new ArrayList<>();
  if(encoded.isEmpty())return marks;
  for(String part:encoded.split(",")){
   String[] fields=part.split(":",-1);if(fields.length!=3||!fields[0].matches("[a-z0-9]+"))throw new IllegalArgumentException("Invalid mark entry");
   int stacks=Integer.parseInt(fields[1]),polarity=Integer.parseInt(fields[2]);
   if(stacks<1||stacks>9999||polarity<0||polarity>2)throw new IllegalArgumentException("Invalid mark values");
   marks.add(new BattleMarksS2CPayload.Mark(fields[0],stacks,polarity));if(marks.size()>32)throw new IllegalArgumentException("Too many marks");
  }return List.copyOf(marks);
 }
 public static String capture(PokemonBattle battle,String message){
  if(battle==null||message==null||!message.contains("|-rocomarks|"))return message;
  List<String> keep=new ArrayList<>();boolean changed=false;
  synchronized(states){
   for(String line:message.split("\n")){
    int offset=line.indexOf("|-rocomarks|");if(offset<0){keep.add(line);continue;}
    try{
     String[] fields=line.substring(offset+"|-rocomarks|".length()).split("\\|",-1);
     if(fields.length!=2||!fields[0].matches("p[1-4]"))throw new IllegalArgumentException("Invalid side");
     var marks=parse(fields[1]);
     var bySide=states.computeIfAbsent(battle,b->new LinkedHashMap<>());bySide.put(fields[0],marks);changed=true;
    }catch(RuntimeException e){com.globalbattle.GlobalBattleCoreMod.LOGGER.warn("Rejected Roco mark snapshot: {}",e.toString());}
   }
   if(changed){List<BattleMarksS2CPayload.SideMarks> sides=new ArrayList<>();states.get(battle).forEach((id,marks)->sides.add(new BattleMarksS2CPayload.SideMarks(id,marks)));BattleNetworking.sendToBattle(battle,new BattleMarksS2CPayload(battle.getBattleId(),sides));if(logged++<12)com.globalbattle.GlobalBattleCoreMod.LOGGER.info("[Rocomon] 印记引擎快照 battle={} {}",battle.getBattleId(),sides);}
  }
  return String.join("\n",keep);
 }
}
