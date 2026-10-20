package com.globalbattle.battle;

import com.cobblemon.mod.common.api.entity.pokemon.MocKEffect;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.entity.pokemon.effects.BattleEffect;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

public final class MenghuaFormEffect extends BattleEffect implements MocKEffect {
   private final PokemonProperties mock;
   private final float scale;

   public MenghuaFormEffect(PokemonProperties mock, float scale) {
      this.mock = mock;
      this.scale = scale;
   }

   public PokemonProperties getMock() {
      return this.mock;
   }

   public float getScale() {
      return this.scale;
   }

   protected void apply(PokemonEntity entity, CompletableFuture<PokemonEntity> progress) {
      entity.getEffects().setMockEffect(this);
      entity.refreshDimensions();
      progress.complete(entity);
   }

   protected void revert(PokemonEntity entity, CompletableFuture<PokemonEntity> progress) {
      if (entity.getEffects().getMockEffect() == this) {
         entity.getEffects().setMockEffect((MocKEffect)null);
         entity.refreshDimensions();
      }

      progress.complete(entity);
   }

   public CompoundTag saveToNbt(HolderLookup.Provider lookup) {
      return new CompoundTag();
   }

   public void loadFromNBT(CompoundTag nbt, HolderLookup.Provider lookup) {
   }
}
