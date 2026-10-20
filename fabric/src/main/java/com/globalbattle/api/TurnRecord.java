package com.globalbattle.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TurnRecord {
   public int turnNumber;
   public final Map<String, MoveUsageRecord> byPokemon = new LinkedHashMap();
   public final List<String> events = new ArrayList();

   public TurnRecord(int turnNumber) {
      this.turnNumber = turnNumber;
   }

   public MoveUsageRecord moveOf(String userPNX) {
      return (MoveUsageRecord)this.byPokemon.get(userPNX);
   }

   public String summarize() {
      StringBuilder sb = (new StringBuilder("回合#")).append(this.turnNumber).append(":");

      for(MoveUsageRecord m : this.byPokemon.values()) {
         sb.append("\n  - ").append(m.summarize());
      }

      return sb.toString();
   }
}
