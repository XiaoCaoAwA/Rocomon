package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.ban.RocoWildFix;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PokemonProperties.class})
public class PokemonPropertiesRocoWildMixin {
   private static int broken;

   @Inject(
      method = {"create(Lnet/minecraft/server/network/ServerPlayerEntity;)Lcom/cobblemon/mod/common/pokemon/Pokemon;"},
      at = @At("RETURN")
   )
   private void globalbattle$fixWild(ServerPlayer player, CallbackInfoReturnable<Pokemon> cir) {
      try {
         RocoWildFix.rewrite((Pokemon)cir.getReturnValue());
      } catch (Throwable t) {
         if (broken++ < 2) {
            GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 野生合规改写失败，本次原样生成。原因: {}", String.valueOf(t));
         }
      }

   }
}
