package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.globalbattle.api.BattleMemory;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class BattleMemoryRegistry {
   private static final Map<UUID, Entry> LIVE = new ConcurrentHashMap();

   private BattleMemoryRegistry() {
   }

   public static Optional<BattleMemory> get(UUID battleId) {
      Entry e = battleId == null ? null : (Entry)LIVE.get(battleId);
      return Optional.ofNullable(e == null ? null : e.memory);
   }

   public static Optional<Entry> entryOf(PokemonBattle battle) {
      if (battle == null) {
         return Optional.empty();
      } else {
         try {
            return Optional.ofNullable((Entry)LIVE.get(battle.getBattleId()));
         } catch (Exception var2) {
            return Optional.empty();
         }
      }
   }

   public static BattleMemory register(PokemonBattle battle) {
      if (battle == null) {
         return null;
      } else {
         UUID id = battle.getBattleId();
         BattleMemory mem = new BattleMemory(id);
         Entry put = new Entry(battle, mem);
         Entry old = (Entry)LIVE.put(id, put);
         return old == null ? mem : old.memory;
      }
   }

   public static BattleMemory unregister(PokemonBattle battle) {
      if (battle == null) {
         return null;
      } else {
         try {
            Entry removed = (Entry)LIVE.remove(battle.getBattleId());
            return removed == null ? null : removed.memory;
         } catch (Exception var2) {
            return null;
         }
      }
   }

   public static int liveCount() {
      return LIVE.size();
   }

   public static List<Entry> allLive() {
      return new ArrayList(LIVE.values());
   }

   public static void clearAll() {
      LIVE.clear();
   }

   public static final class Entry {
      public final PokemonBattle battle;
      public final BattleMemory memory;

      public Entry(PokemonBattle battle, BattleMemory memory) {
         this.battle = battle;
         this.memory = memory;
      }
   }
}
