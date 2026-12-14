package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.types.ElementalType;
import com.globalbattle.client.RocoTypeMatchup;
import java.util.Set;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"party.extras.cobblemon.client.gui.TeamAnalyzer"}
)
public class PartyExtrasTeamAnalyzerChartMixin {
   @Inject(
      remap = false,
      require = 0,
      method = {"getSingleTypeEffectiveness"},
      at = @At("HEAD"),
      cancellable = true
   )
   private static void rocomon$useRocoChart(String attacker, String defender, CallbackInfoReturnable<Double> cir) {
      if (RocoTypeMatchup.isRocoName(attacker) || RocoTypeMatchup.isRocoName(defender)) {
         Double e = RocoTypeMatchup.single(attacker, defender);
         if (e != null) {
            cir.setReturnValue(e);
         }

      }
   }

   @Inject(
      remap = false,
      require = 0,
      method = {"getElementalTypeFromName(Ljava/lang/String;)Lcom/cobblemon/mod/common/api/types/ElementalType;"},
      at = @At("RETURN"),
      cancellable = true
   )
   private static void rocomon$typeFromRocoName(String raw, CallbackInfoReturnable<ElementalType> cir) {
      if (cir.getReturnValue() == null) {
         ElementalType t = RocoTypeMatchup.byName(raw);
         if (t != null) {
            cir.setReturnValue(t);
         }

      }
   }

   @Inject(
      remap = false,
      require = 0,
      method = {"getWeaknesses(Ljava/lang/String;Ljava/lang/String;)Ljava/util/Set;"},
      at = @At("RETURN"), cancellable = true
   )
   private static void rocomon$addRocoWeaknesses(String t1, String t2, CallbackInfoReturnable<Set<String>> cir) {
      if(cir.getReturnValue()==null)return;
      var updated=new java.util.LinkedHashSet<String>(cir.getReturnValue());
      rocomon$augment(updated,t1,t2,true);
      cir.setReturnValue(updated);
   }

   @Inject(
      remap = false,
      require = 0,
      method = {"getResistances(Ljava/lang/String;Ljava/lang/String;)Ljava/util/Set;"},
      at = @At("RETURN"), cancellable = true
   )
   private static void rocomon$addRocoResistances(String t1, String t2, CallbackInfoReturnable<Set<String>> cir) {
      if(cir.getReturnValue()==null)return;
      var updated=new java.util.LinkedHashSet<String>(cir.getReturnValue());
      rocomon$augment(updated,t1,t2,false);
      cir.setReturnValue(updated);
   }

   private static void rocomon$augment(Set<String> out, String t1, String t2, boolean weak) {
      if (out != null) {
         boolean roco=com.globalbattle.rules.SystemSwitches.rocoBattleSystem();
         if(t1==null || t1.isBlank())return;
         out.removeIf(id->!RocoTypeMatchup.allowedAttack(id.toLowerCase(java.util.Locale.ROOT),roco));
         for(String atk : RocoTypeMatchup.modeAttackers(roco)) {
            Double a = RocoTypeMatchup.single(atk, t1);
            if (a != null) {
               double e = a;
               if (t2 != null && !t2.isEmpty() && !t2.equalsIgnoreCase(t1)) {
                  Double b = RocoTypeMatchup.single(atk, t2);
                  if (b == null) {
                     continue;
                  }

                  e *= b;
               }

               if (weak) {
                  if (!(e > (double)1.0F)) {
                     continue;
                  }
               } else if (!(e < (double)1.0F)) {
                  continue;
               }

               out.add(atk);
            }
         }

      }
   }
}
