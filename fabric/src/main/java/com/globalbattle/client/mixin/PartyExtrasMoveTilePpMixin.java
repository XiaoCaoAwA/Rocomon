package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.client.RocoCost;
import com.globalbattle.rules.SystemSwitches;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(
   targets = {"party.extras.cobblemon.client.SummaryMoveTileRenderer"}
)
public class PartyExtrasMoveTilePpMixin {
   @ModifyArg(
      remap = false,
      require = 0,
      method = {"renderSummaryTile", "renderMoveSwapTile"},
      at = @At(
   value = "INVOKE",
   target = "Lparty/extras/cobblemon/client/SummaryMoveTileRenderer;renderTile(Lnet/minecraft/class_332;IIIILcom/cobblemon/mod/common/api/moves/MoveTemplate;Lcom/cobblemon/mod/common/api/types/ElementalType;Ljava/lang/String;Lcom/cobblemon/mod/common/pokemon/Pokemon;ZZZ)V"
),
      index = 7
   )
   private static String rocomon$energyInsteadOfPp(GuiGraphics context, int x, int y, int width, int height, MoveTemplate move, ElementalType type, String pp, Pokemon mon, boolean a, boolean b, boolean c) {
      if (!SystemSwitches.rocoBattleSystem()) {
         return pp;
      } else {
         return move == null ? pp : Integer.toString(RocoCost.ofTemplate(move));
      }
   }
}
