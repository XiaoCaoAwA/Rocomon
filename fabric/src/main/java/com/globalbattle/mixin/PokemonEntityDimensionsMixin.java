package com.globalbattle.mixin;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.FormData;
import com.globalbattle.GlobalBattleCoreMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PokemonEntity.class})
public abstract class PokemonEntityDimensionsMixin {
   @Unique
   private FormData globalbattle$lastExposedForm;
   @Unique
   private static int globalbattle$serverLogCount;
   @Unique
   private static int globalbattle$clientLogCount;

   @Inject(
      method = {"tick"},
      at = @At("TAIL")
   )
   private void globalbattle$syncHitboxWithExposedForm(CallbackInfo ci) {
      PokemonEntity self = (PokemonEntity)(Object)this;

      FormData exposed;
      try {
         exposed = self.getExposedForm();
      } catch (Throwable var8) {
         return;
      }

      if (exposed != this.globalbattle$lastExposedForm) {
         float widthBefore = self.getBbWidth();
         float heightBefore = self.getBbHeight();
         this.globalbattle$lastExposedForm = exposed;
         self.refreshDimensions();
         boolean changed = self.getBbWidth() != widthBefore || self.getBbHeight() != heightBefore;
         if (changed) {
            boolean client = self.level().isClientSide;
            if (client) {
               if (globalbattle$clientLogCount >= 8) {
                  return;
               }
            } else if (globalbattle$serverLogCount >= 8) {
               return;
            }

            if (client) {
               ++globalbattle$clientLogCount;
            } else {
               ++globalbattle$serverLogCount;
            }

            GlobalBattleCoreMod.LOGGER.info("[GlobalBattle] 碰撞盒重算 client={} form={} {}x{} -> {}x{}", new Object[]{client, exposed == null ? "null" : exposed.getName(), widthBefore, heightBefore, self.getBbWidth(), self.getBbHeight()});
         }
      }
   }
}
