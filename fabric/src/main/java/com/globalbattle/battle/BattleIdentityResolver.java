package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.ActiveBattlePokemon;
import com.cobblemon.mod.common.battles.BattleSide;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.api.BattleMemory;
import com.globalbattle.api.PokemonMemory;
import java.util.UUID;

public final class BattleIdentityResolver {
   private BattleIdentityResolver() {
   }

   public static void refresh(PokemonMemory pm, ActiveBattlePokemon abp) {
      if (pm != null && abp != null) {
         try {
            BattlePokemon bp = abp.getBattlePokemon();
            if (bp == null) {
               return;
            }

            Pokemon eff = bp.getEffectedPokemon();
            if (eff != null) {
               if (pm.speciesId == null) {
                  try {
                     pm.speciesId = eff.getSpecies().getName();
                  } catch (Exception var71) {
                     pm.speciesId = null;
                  }
               }

               if (pm.displayName == null) {
                  try {
                     pm.displayName = eff.getDisplayName(false).getString();
                  } catch (Exception var6) {
                     pm.displayName = null;
                  }
               }

               try {
                  pm.primaryType = eff.getPrimaryType() == null ? null : eff.getPrimaryType().getName();
                  pm.secondaryType = eff.getSecondaryType() == null ? null : eff.getSecondaryType().getName();
               } catch (Exception var5) {
               }
            }

            if (pm.sideId == null) {
               String pnx = abp.getActorShowdownId();
               pm.sideId = pnx == null ? null : BattleMemory.sideIdOf(pnx);
            }
         } catch (Exception var8) {
         }
      }

   }

   public static boolean isPlayerSide(PokemonBattle battle, String pnx) {
      try {
         String side = BattleMemory.sideIdOf(pnx);
         if (side == null) {
            return false;
         }

         for(BattleSide s : battle.getSides()) {
            if (s.getActors() != null) {
               for(BattleActor actor : s.getActors()) {
                  String sid = actor.getShowdownId();
                  if (sid != null && sid.equalsIgnoreCase(side)) {
                     UUID u = actor.getUuid();
                     if (u == null) {
                        return false;
                     }

                     for(UUID pu : battle.getPlayerUUIDs()) {
                        if (pu.equals(u)) {
                           return true;
                        }
                     }

                     return false;
                  }
               }
            }
         }
      } catch (Exception var13) {
      }

      return false;
   }
}
