package com.globalbattle.settings;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.battles.BattleSide;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.ban.RocoHeldItems;
import com.globalbattle.rules.MonRules;
import com.globalbattle.rules.RocoMoveGate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

public final class BattleSystemAccess {
   private BattleSystemAccess() {
   }

   public static boolean enabled(PokemonBattle var0) {
      return var0 != null && ModePolicy.roco(var0.getFormat()) ? (Boolean)ModePolicy.with(true, () -> validate(var0)) : false;
   }

   private static boolean validate(PokemonBattle var0) {
      boolean var1 = false;

      for(BattleSide var3 : var0.getSides()) {
         for(BattleActor var7 : var3.getActors()) {
            for(BattlePokemon var9 : var7.getPokemonList()) {
               Pokemon var10 = var9 == null ? null : var9.getOriginalPokemon();
               if (var10 != null) {
                  var1 = true;
                  if (problem(var10) != null) {
                     return false;
                  }
               }
            }
         }
      }

      return var1;
   }

   public static String problem(Pokemon var0) {
      if (!MonRules.isRocoSide(var0)) {
         return "洛克模式只允许洛克精灵参战，请更换队伍或选择宝可梦模式。";
      } else {
         MonRules.forget(var0);
         if (!MonRules.usesRocoRules(var0)) {
            return "招式或特性不符合洛克条款：" + MonRules.reason(var0);
         } else {
            ItemStack var1 = var0.heldItem();
            if (var1 != null && !var1.isEmpty()) {
               String var2 = BuiltInRegistries.ITEM.getKey(var1.getItem()).toString();
               if (!RocoHeldItems.allowed(var2)) {
                  return "洛克模式禁止此携带物：" + var2;
               }
            }

            if (var0.getMoveSet() != null) {
               for(Move var3 : var0.getMoveSet().getMoves()) {
                  if (var3 != null && RocoMoveGate.blockedByName(var3.getName())) {
                     return "此招式仅限宝可梦模式：" + var3.getName();
                  }
               }
            }

            return null;
         }
      }
   }
}
