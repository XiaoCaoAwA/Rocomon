package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.battle.EnergySync;
import com.globalbattle.battle.RocoGateSync;
import com.globalbattle.battle.RocoLedgerSync;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(
   targets = {"com.cobblemon.mod.common.battles.ShowdownInterpreter"},
   remap = false
)
public abstract class ShowdownEnergyCaptureMixin {
   private static int globalbattle$captureLog;

   @ModifyVariable(
      method = {"interpretMessage$lambda$0(Lcom/cobblemon/mod/common/api/battles/model/PokemonBattle;Ljava/lang/String;)Lkotlin/Unit;"},
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0,
      remap = false,
      require = 0
   )
   private static String globalbattle$capture(String message, PokemonBattle battle) {
      RocoGateSync.sync(battle);
      String stripped = message;
      if(stripped!=null && stripped.contains("|debug|gbrocostat|")) {
         java.util.List<String> keep=new java.util.ArrayList<>();
         for(String line:stripped.split("\\n")) {
            if(line.contains("|debug|gbrocostat|")) com.globalbattle.battle.StageSync.observe(battle,line);
            else keep.add(line);
         }
         stripped=String.join("\n",keep);
      }
      stripped = com.globalbattle.battle.MarkSnapshotSync.capture(battle, stripped);
      stripped = EnergySync.capture(battle, stripped);
      stripped = RocoLedgerSync.capture(battle, stripped);
      if (stripped != message && globalbattle$captureLog < 3) {
         ++globalbattle$captureLog;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 能量接缝已挂上（第 {} 次截到机器行）", globalbattle$captureLog);
      }

      return stripped;
   }
}
