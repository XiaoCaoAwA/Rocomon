package com.globalbattle.api;

import java.util.LinkedHashMap;
import java.util.Map;

public class SideMemory {
   public final String sideId;
   public boolean hasPlayer;
   public final Map<String, PokemonMemory> pokemon = new LinkedHashMap();
   public final Map<String, MarkState> marks = new LinkedHashMap();

   public SideMemory(String sideId) {
      this.sideId = sideId;
   }

   public MarkState noteMarkStart(String markId, String displayName, int turn) {
      MarkState m = (MarkState)this.marks.get(markId);
      if (m == null) {
         m = new MarkState(markId, turn);
         m.displayName = displayName;
         this.marks.put(markId, m);
      } else {
         ++m.stacks;
         if (displayName != null) {
            m.displayName = displayName;
         }
      }

      return m;
   }

   public void noteMarkEnd(String markId) {
      this.marks.remove(markId);
   }

   public PokemonMemory pokemonOf(String pnx) {
      return (PokemonMemory)this.pokemon.get(pnx);
   }

   public PokemonMemory ensurePokemon(String pnx) {
      return (PokemonMemory)this.pokemon.computeIfAbsent(pnx, PokemonMemory::new);
   }
}
