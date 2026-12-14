package com.globalbattle.client;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.rules.ModeProfileResolver;
import com.globalbattle.rules.ModeProfileResolver.Mode;
import com.globalbattle.rules.ModeProfileResolver.Profile;
import com.globalbattle.rules.SystemSwitches;
import java.util.List;
import java.util.Map;


public final class SummaryModeDataAdapter {
   private SummaryModeDataAdapter() {}
   private static Mode viewedMode;
   public static void setViewedMode(Mode mode) { viewedMode = mode; }

   public static Mode mode() {
      return viewedMode != null ? viewedMode : (SystemSwitches.rocoBattleSystem() ? Mode.ROCO : Mode.POKEMON);
   }

   public static Profile profile(Pokemon pokemon) {
      if (pokemon == null || pokemon.getSpecies() == null) return null;
      String species = pokemon.getSpecies().getResourceIdentifier().getPath();
      return ModeProfileResolver.get(ModeProfileResolver.formId(species, pokemon.getForm().getName()), mode());
   }

   public static Map<String, Integer> stats(Pokemon pokemon) {
      Profile p = profile(pokemon);
      return p == null ? Map.of() : p.stats();
   }

   public static List<String> types(Pokemon pokemon) {
      Profile p = profile(pokemon);
      return p == null ? List.of() : p.types();
   }

   public static List<String> abilities(Pokemon pokemon) {
      Profile p = profile(pokemon);
      if(p==null)return List.of();
      if(p.abilities().isEmpty()&&mode()==Mode.ROCO)return ModeProfileResolver.pokemon(p.species()).abilities();
      return p.abilities();
   }

   public static List<String> moves(Pokemon pokemon) {
      Profile p = profile(pokemon);
      return p == null ? List.of() : p.moves();
   }

   public static String moveDescription(String moveId) {
      if (moveId == null || moveId.isBlank()) return "";
      return "cobblemon.move." + moveId.toLowerCase(java.util.Locale.ROOT) + "." + (mode() == Mode.ROCO ? "roco.description" : "pokemon.description");
   }
}


