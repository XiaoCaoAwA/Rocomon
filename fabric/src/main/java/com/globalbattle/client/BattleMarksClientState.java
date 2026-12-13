package com.globalbattle.client;
import com.globalbattle.marks.MarkCatalog;
import java.util.*;
public final class BattleMarksClientState {
 private static final Map<UUID,Map<String,List<View>>> battles=new LinkedHashMap<>();
 private static boolean everReceived;
 public static synchronized void replace(UUID battleId,Map<String,List<View>> next){
  everReceived=true;Map<String,List<View>> copy=new HashMap<>();if(next!=null)next.forEach((k,v)->copy.put(k,List.copyOf(v)));
  battles.put(battleId,Map.copyOf(copy));while(battles.size()>8)battles.remove(battles.keySet().iterator().next());
 }
 public static synchronized boolean everReceived(){return everReceived;}
 public static synchronized void clear(){battles.clear();everReceived=false;}
 public static List<View> of(String sideId){var b=com.cobblemon.mod.common.client.CobblemonClient.INSTANCE.getBattle();return b==null?List.of():of(b.getBattleId(),sideId);}
 public static synchronized List<View> of(UUID battleId,String sideId){return battles.getOrDefault(battleId,Map.of()).getOrDefault(sideId,List.of());}
 public record View(String id,int stacks,MarkCatalog.Polarity polarity){}
}
