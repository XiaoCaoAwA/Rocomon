package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.ShowdownActionRequest;
import com.cobblemon.mod.common.battles.ShowdownMoveset;
import com.cobblemon.mod.common.battles.ShowdownMoveset.Gimmick;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.rules.MonRules;
import com.globalbattle.settings.BattleSystemAccess;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ShowdownActionRequest.class})
public abstract class ShowdownGimmickBanMixin {
   private static boolean globalbattle$logged;
   private static int globalbattle$broken;

   @Inject(
      method = {"sanitize"},
      at = @At("TAIL"),
      remap = false,
      require = 0
   )
   private void globalbattle$banAllGimmicks(PokemonBattle var1, BattleActor var2, CallbackInfo var3) {
      try {
         List<BattlePokemon> var4 = var2 == null ? null : var2.getPokemonList();
         if (var4 != null && !var4.isEmpty()) {
            boolean var5 = false;

            for(BattlePokemon var7 : var4) {
               Pokemon var8 = var7 == null ? null : var7.getOriginalPokemon();
               if (var8 != null && (MonRules.usesRocoRules(var8) || MonRules.hasRocoType(var8))) {
                  var5 = true;
                  break;
               }
            }

            if (!var5) {
               return;
            }
         }

         int var11 = 0;
         boolean var12 = BattleSystemAccess.enabled(var2.getBattle());
         List<ShowdownMoveset> var13 = ((ShowdownActionRequest)(Object)this).getActive();
         if (var13 == null) {
            return;
         }

         for(ShowdownMoveset var9 : var13) {
            if (var9 != null) {
               var9.blockGimmick(Gimmick.MEGA_EVOLUTION);
               var9.blockGimmick(Gimmick.ULTRA_BURST);
               var9.blockGimmick(Gimmick.Z_POWER);
               var9.blockGimmick(Gimmick.DYNAMAX);
               if (var12) {
                  var9.blockGimmick(Gimmick.TERASTALLIZATION);
               }

               var9.setMaxMoves((List)null);
               var9.setCanZMove((List)null);
               ++var11;
            }
         }

         if (!globalbattle$logged && var11 > 0) {
            globalbattle$logged = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 变身总闸已封 封了={} 份招式表（Mega/Z/极巨/究极爆发照旧，钛金跟着洛克玩法那一格）", var11);
         }
      } catch (Throwable var10) {
         if (globalbattle$broken++ < 2) {
            GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 变身总闸异常，本次跳过。原因: {}", String.valueOf(var10));
         }
      }

   }
}
