package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.ShowdownInterpreter;
import com.globalbattle.GlobalBattleCoreMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ShowdownInterpreter.class})
public abstract class ShowdownMessageProbeMixin {
   @Unique
   private static final int globalbattle$HEAD_LINES = 3;
   @Unique
   private static final int globalbattle$MARK_LINES = 40;
   @Unique
   private static final int globalbattle$EVERY = 200;
   @Unique
   private static int globalbattle$total = 0;
   @Unique
   private static int globalbattle$shown = 0;
   @Unique
   private static int globalbattle$sideStart = 0;
   @Unique
   private static int globalbattle$activate = 0;

   @Inject(
      method = {"interpretMessage$lambda$0(Lcom/cobblemon/mod/common/api/battles/model/PokemonBattle;Ljava/lang/String;)Lkotlin/Unit;"},
      at = @At("HEAD"),
      remap = false
   )
   private static void globalbattle$probe(PokemonBattle battle, String message, CallbackInfoReturnable<Object> ci) {
      if (message != null && !message.contains("|-rocoslots|") && !message.contains("|-rocoenergy|")) {
         ++globalbattle$total;
         int size = -1;

         try {
            size = battle.getShowdownMessages().size();
         } catch (Throwable var6) {
         }

         if (globalbattle$total <= 3) {
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 探针 原始行#{} 列表长度={} 行=[{}] 长度={}", new Object[]{globalbattle$total, size, message, message.length()});
         }

         boolean side = message.contains("-sidestart");
         boolean act = message.contains("-activate");
         if (side) {
            ++globalbattle$sideStart;
         }

         if (act) {
            ++globalbattle$activate;
         }

         if ((side || act) && globalbattle$shown < 40) {
            ++globalbattle$shown;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 探针 命中 {} 累计 sidestart={} activate={} 列表长度={} 行=[{}]", new Object[]{side ? "-sidestart" : "-activate", globalbattle$sideStart, globalbattle$activate, size, message});
         }

         if (globalbattle$total % 200 == 0) {
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 探针 累计原始行={} 其中 sidestart={} activate={}", new Object[]{globalbattle$total, globalbattle$sideStart, globalbattle$activate});
         }

      }
   }
}
