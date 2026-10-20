package com.globalbattle.api;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.globalbattle.battle.BattleMemoryRegistry;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public final class GlobalBattleApi {
   private static final PokemonMemory EMPTY = new PokemonMemory("__empty__");

   private GlobalBattleApi() {
   }

   public static Optional<BattleMemory> battle(UUID battleId) {
      return BattleMemoryRegistry.get(battleId);
   }

   public static Optional<BattleMemory> battleOf(PokemonBattle battle) {
      return battle == null ? Optional.empty() : BattleMemoryRegistry.entryOf(battle).map((e) -> e.memory);
   }

   public static int liveBattleCount() {
      return BattleMemoryRegistry.liveCount();
   }

   public static List<BattleMemory> allLiveBattles() {
      return (List)BattleMemoryRegistry.allLive().stream().map((e) -> e.memory).collect(Collectors.toList());
   }

   public static String lastMoveTypeUsedBy(PokemonBattle battle, String pnx) {
      return battle != null && pnx != null ? (String)battleOf(battle).map((m) -> {
         PokemonMemory pm = m.pokemon(pnx);
         if (pm == null) {
            return null;
         } else {
            int t = battleTurn(battle);
            return t > 1 ? pm.lastTypeUsedBefore(t) : pm.lastMoveTypeUsed();
         }
      }).orElse(null) : null;
   }

   public static MoveUsageRecord lastMoveUsedBeforeTurn(PokemonBattle battle, String pnx, int beforeTurn) {
      return battle != null && pnx != null ? (MoveUsageRecord)battleOf(battle).map((m) -> {
         PokemonMemory pm = m.pokemon(pnx);
         return pm == null ? null : pm.lastMoveUsedBefore(beforeTurn);
      }).orElse(null) : null;
   }

   private static int battleTurn(PokemonBattle battle) {
      try {
         return battle.getTurn();
      } catch (Exception var2) {
         return 0;
      }
   }

   public static String lastReceivedTypeBy(PokemonBattle battle, String pnx) {
      return (String)battleOf(battle).map((m) -> pokemonOf(m, pnx).lastReceivedType()).orElse(null);
   }

   public static MoveUsageRecord lastMoveUsedBy(PokemonBattle battle, String pnx) {
      return (MoveUsageRecord)battleOf(battle).map((m) -> pokemonOf(m, pnx).lastMoveUsed()).orElse(null);
   }

   public static MoveUsageRecord lastMoveReceivedBy(PokemonBattle battle, String pnx) {
      return (MoveUsageRecord)battleOf(battle).map((m) -> pokemonOf(m, pnx).lastMoveReceived()).orElse(null);
   }

   public static String moveTypeUsedNturnsAgo(PokemonBattle battle, String pnx, int back) {
      return (String)battleOf(battle).map((m) -> {
         MoveUsageRecord r = m.lastMoveOf(pnx, back);
         return r == null ? null : r.type;
      }).orElse(null);
   }

   public static List<TurnRecord> turnsOf(PokemonBattle battle) {
      return (List)battleOf(battle).map((m) -> m.turns).orElse(List.of());
   }

   public static List<MarkState> marksOf(PokemonBattle battle, String pnx) {
      return battle != null && pnx != null ? (List)battleOf(battle).map((m) -> {
         SideMemory s = m.side(BattleMemory.sideIdOf(pnx));
         return s == null ? List.of() : List.copyOf(s.marks.values());
      }).orElse(List.of()) : List.of();
   }

   private static PokemonMemory pokemonOf(BattleMemory m, String pnx) {
      if (m != null && pnx != null) {
         PokemonMemory pm = m.pokemon(pnx);
         return pm == null ? EMPTY : pm;
      } else {
         return EMPTY;
      }
   }
}
