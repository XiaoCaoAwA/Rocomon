package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.RocoTypeMatchup;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"party.extras.cobblemon.client.gui.PokemonWeaknessHelper"}
)
public class PartyExtrasWeaknessMixin {
   private static int logged;
   private static final String TYPE_MATCHUP_RESULT = "party.extras.cobblemon.client.gui.PokemonWeaknessHelper$TypeMatchupResult";
   private static final String WEAKNESS_RESULT = "party.extras.cobblemon.client.gui.PokemonWeaknessHelper$WeaknessResult";

   @Inject(
      remap = false,
      require = 0,
      cancellable = true,
      method = {"getFullTypeMatchup(Lcom/cobblemon/mod/common/pokemon/Pokemon;)Lparty/extras/cobblemon/client/gui/PokemonWeaknessHelper$TypeMatchupResult;"},
      at = @At("HEAD")
   )
   private static void rocomon$fullMatchup(Pokemon mon, CallbackInfoReturnable<Object> cir) {
      RocoTypeMatchup.Buckets b = take(mon);
      if (b != null) {
         Object out = newResult("party.extras.cobblemon.client.gui.PokemonWeaknessHelper$TypeMatchupResult");
         if (out != null) {
            put(out, "x4Weaknesses", b.x4Weaknesses);
            put(out, "x2Weaknesses", b.x2Weaknesses);
            put(out, "x2Resistances", b.x2Resistances);
            put(out, "x4Resistances", b.x4Resistances);
            put(out, "immunities", b.immunities);
            cir.setReturnValue(out);
         }
      }
   }

   @Inject(
      remap = false,
      require = 0,
      cancellable = true,
      method = {"getWeaknessesCategorized(Lcom/cobblemon/mod/common/pokemon/Pokemon;)Lparty/extras/cobblemon/client/gui/PokemonWeaknessHelper$WeaknessResult;"},
      at = @At("HEAD")
   )
   private static void rocomon$categorized(Pokemon mon, CallbackInfoReturnable<Object> cir) {
      RocoTypeMatchup.Buckets b = take(mon);
      if (b != null) {
         Object out = newResult("party.extras.cobblemon.client.gui.PokemonWeaknessHelper$WeaknessResult");
         if (out != null) {
            boolean custom=net.minecraft.client.Minecraft.getInstance().screen instanceof com.cobblemon.mod.common.client.gui.summary.Summary;
            put(out, "x4Weaknesses", custom?List.of():b.x4Weaknesses);
            put(out, "x2Weaknesses", custom?List.of():b.x2Weaknesses);
            note(b.x2Weaknesses.size() + b.x4Weaknesses.size(), b.x2Weaknesses.size(), b.x4Weaknesses.size());
            cir.setReturnValue(out);
         }
      }
   }

   @Inject(
      remap = false,
      require = 0,
      cancellable = true,
      method = {"getWeaknesses(Lcom/cobblemon/mod/common/pokemon/Pokemon;)Ljava/util/List;"},
      at = @At("HEAD")
   )
   private static void rocomon$weaknessList(Pokemon mon, CallbackInfoReturnable<List<ElementalType>> cir) {
      RocoTypeMatchup.Buckets b = take(mon);
      if (b != null) {
         List<ElementalType> all = new ArrayList(b.x4Weaknesses);
         all.addAll(b.x2Weaknesses);
         cir.setReturnValue(all);
      }
   }

   private static void note(int total, int x2, int x4) {
      if (logged < 6) {
         ++logged;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 弱点那一栏接管 克=共{}项（×2={} 高倍={}）", new Object[]{total, x2, x4});
      }
   }

   private static RocoTypeMatchup.Buckets take(Pokemon mon) {
      return RocoTypeMatchup.covers(mon) ? RocoTypeMatchup.compute(mon) : null;
   }

   private static Object newResult(String k) {
      try {
         return Class.forName(k).getDeclaredConstructor().newInstance();
      } catch (RuntimeException | ReflectiveOperationException var2) {
         return null;
      }
   }

   private static void put(Object target, String field, List<ElementalType> value) {
      try {
         Field f = target.getClass().getField(field);
         f.set(target, new ArrayList(value));
      } catch (RuntimeException | ReflectiveOperationException var4) {
      }

   }
}
