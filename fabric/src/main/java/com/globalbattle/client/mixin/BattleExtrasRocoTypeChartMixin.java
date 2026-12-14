package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.RocoTypeMatchup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"name.modid.client.TypeChart"}
)
public abstract class BattleExtrasRocoTypeChartMixin {
   private static boolean logged;

   // Battle Extras 6.1 draws the label and tooltip through independent entry points.
   @Inject(method = "getEffectiveness(Lcom/cobblemon/mod/common/api/moves/MoveTemplate;Lcom/cobblemon/mod/common/api/types/ElementalType;Lcom/cobblemon/mod/common/api/types/ElementalType;)F",
           at = @At("HEAD"), cancellable = true, remap = false, require = 0)
   private static void rocomon$moveMatchup(MoveTemplate move, ElementalType primary, ElementalType secondary, CallbackInfoReturnable<Float> cir) {
      if (move != null && RocoTypeMatchup.inRocoBattle()) {
         cir.setReturnValue(RocoTypeMatchup.rocoEffectiveness(
            RocoTypeMatchup.showdownId(move.getElementalType()),
            RocoTypeMatchup.showdownId(primary), RocoTypeMatchup.showdownId(secondary)));
      }
   }

   @Inject(
      method = {"getEffectivenessAgainstTypes(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)F"},
      at = @At("RETURN"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private static void rocomon$rocoMatchup(String attacker, String def1, String def2, CallbackInfoReturnable<Float> cir) {
      if (attacker != null) {
         if (RocoTypeMatchup.inRocoBattle()) {
            cir.setReturnValue(RocoTypeMatchup.rocoEffectiveness(attacker,def1,def2));
            return;
         }
         boolean involvesRoco = RocoTypeMatchup.isRocoName(attacker) || RocoTypeMatchup.isRocoName(def1) || RocoTypeMatchup.isRocoName(def2);
         if (involvesRoco) {
            double mul = (double)1.0F;
            boolean any = false;

            for(String def : new String[]{def1, def1!=null && def1.equalsIgnoreCase(def2)?null:def2}) {
               if (def != null) {
                  Double e = RocoTypeMatchup.single(attacker, def);
                  if (e != null) {
                     mul *= e;
                     any = true;
                  }
               }
            }

            if (any) {
               mul=RocoTypeMatchup.multiplier(mul,false);
               cir.setReturnValue((float)mul);
               if (!logged) {
                  logged = true;
                  GlobalBattleCoreMod.LOGGER.info("[Rocomon] battle-extras 克制关系统上洛克系：攻={} 守={}/{} 倍率={}（源 = MSD 已装载的那本账，不写第二份）", new Object[]{attacker, def1, def2, mul});
               }

            }
         }
      }
   }
}
