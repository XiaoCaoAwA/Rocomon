package com.globalbattle.api;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BattleMemory {
   public final UUID battleId;
   public final long startedAtMs;
   public final List<TurnRecord> turns = new ArrayList();
   public final Map<String, SideMemory> sides = new LinkedHashMap();
   public String battleTypeLabel = "unknown";
   public int processedLogLines;
   public String lastProcessedTail;
   public String pushedMarksSignature;
   public final Map<String, Double> pendingDamageMultipliers = new HashMap();
   public final List<String> matchedRules = new ArrayList();
   public final Map<String, Integer> bannedMoveHits = new HashMap();

   public BattleMemory(UUID battleId) {
      this.battleId = battleId;
      this.startedAtMs = System.currentTimeMillis();
   }

   public TurnRecord currentTurn() {
      return this.turns.isEmpty() ? null : (TurnRecord)this.turns.get(this.turns.size() - 1);
   }

   public TurnRecord startTurn(int turnNumber) {
      TurnRecord t = new TurnRecord(turnNumber);
      this.turns.add(t);
      return t;
   }

   public SideMemory ensureSide(String sideId) {
      return (SideMemory)this.sides.computeIfAbsent(sideId, SideMemory::new);
   }

   public SideMemory side(String sideId) {
      return (SideMemory)this.sides.get(sideId);
   }

   public PokemonMemory pokemon(String pnx) {
      String side = sideIdOf(pnx);
      SideMemory s = (SideMemory)this.sides.get(side);
      return s == null ? null : s.pokemonOf(pnx);
   }

   public static String sideIdOf(String pnx) {
      if (pnx != null && pnx.length() >= 2) {
         char last = pnx.charAt(pnx.length() - 1);
         return Character.isLetter(last) ? pnx.substring(0, pnx.length() - 1) : pnx;
      } else {
         return pnx;
      }
   }

   public MoveUsageRecord lastMoveOf(String pnx, int back) {
      int idx = this.turns.size() - 1 - back;
      return idx < 0 ? null : ((TurnRecord)this.turns.get(idx)).moveOf(pnx);
   }

   public String summarize() {
      StringBuilder sb = (new StringBuilder("战斗 ")).append(this.battleId).append(" 类型=").append(this.battleTypeLabel).append(" 回合数=").append(this.turns.size()).append(" 时长=").append((System.currentTimeMillis() - this.startedAtMs) / 1000L).append("s");

      for(SideMemory side : this.sides.values()) {
         sb.append("\n[side ").append(side.sideId).append(" player=").append(side.hasPlayer).append("]");

         for(PokemonMemory pm : side.pokemon.values()) {
            sb.append("\n  ").append(pm.pnx).append(" ").append(pm.speciesId == null ? "?" : pm.speciesId).append(" 最近技能=").append(pm.lastMoveTypeUsed());
         }
      }

      return sb.toString();
   }
}
