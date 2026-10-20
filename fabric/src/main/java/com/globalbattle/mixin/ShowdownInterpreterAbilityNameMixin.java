package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.battles.interpreter.Effect;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.text.TextKt;
import com.cobblemon.mod.common.battles.ShowdownInterpreter;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.util.LocalizationUtilsKt;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.util.Ids;
import kotlin.Unit;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ShowdownInterpreter.class})
public abstract class ShowdownInterpreterAbilityNameMixin {
   private static int globalbattle$logged = 0;

   @Inject(
      method = {"broadcastAbility$lambda$0"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void globalbattle$localizeAbilityName(BattlePokemon pokemon, Effect effect, PokemonBattle battle, CallbackInfoReturnable<Unit> ci) {
      try {
         String raw = effect.getTypelessData();
         String id = Ids.toId(raw);
         if (id.isEmpty()) {
            return;
         }

         String key = "cobblemon.ability." + id;
         if (!Language.getInstance().has(key)) {
            return;
         }

         battle.broadcastChatMessage(TextKt.yellow(LocalizationUtilsKt.battleLang("ability.generic", new Object[]{pokemon.getName(), Component.translatable(key)})));
         if (globalbattle$logged < 10) {
            ++globalbattle$logged;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 特性名已汉化 {} → {} 累计 {} 条", new Object[]{raw, key, globalbattle$logged});
         }

         ci.setReturnValue(Unit.INSTANCE);
      } catch (Throwable var7) {
      }

   }
}
