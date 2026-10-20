package com.globalbattle.settings;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.BattleStartResult;
import com.cobblemon.mod.common.battles.ErroredBattleStart;
import java.util.ArrayList;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;

public final class DeferredBattleStart extends BattleStartResult {
   private BattleStartResult resolved;
   private final ArrayList<Function1<? super PokemonBattle, Unit>> success = new ArrayList();
   private final ArrayList<Function1<? super ErroredBattleStart, Unit>> errors = new ArrayList();

   public BattleStartResult ifSuccessful(Function1<? super PokemonBattle, Unit> var1) {
      if (this.resolved == null) {
         this.success.add(var1);
      } else {
         this.resolved.ifSuccessful(var1);
      }

      return this;
   }

   public BattleStartResult ifErrored(Function1<? super ErroredBattleStart, Unit> var1) {
      if (this.resolved == null) {
         this.errors.add(var1);
      } else {
         this.resolved.ifErrored(var1);
      }

      return this;
   }

   public void resolve(BattleStartResult var1) {
      if (this.resolved == null) {
         this.resolved = var1;
         var var2 = new ArrayList<>(this.success);
         var var3 = new ArrayList<>(this.errors);
         this.success.clear();
         this.errors.clear();

         for(Function1 var5 : var2) {
            var1.ifSuccessful(var5);
         }

         for(Function1 var7 : var3) {
            var1.ifErrored(var7);
         }

      }
   }
}
