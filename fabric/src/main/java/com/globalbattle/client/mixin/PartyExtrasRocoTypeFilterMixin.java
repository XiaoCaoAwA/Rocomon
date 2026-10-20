package com.globalbattle.client.mixin;

import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.RocoTypeFilterWords;
import com.globalbattle.rules.SystemSwitches;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"party.extras.cobblemon.client.MoveSwapCategoryTracker"}
)
public abstract class PartyExtrasRocoTypeFilterMixin {
   private static boolean loggedOnce;

   @Inject(
      method = {"getTypeFilters()Ljava/util/List;"},
      at = @At("RETURN"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private static void rocomon$appendRocoTypes(CallbackInfoReturnable<List<String>> cir) {
      List<String> his = (List)cir.getReturnValue();
      if (his != null) {
         List<String> extra = RocoTypeFilterWords.rocoFilterIds();
         if (!extra.isEmpty()) {
            List<String> out = new ArrayList(his.size() + extra.size());
            out.addAll(his);
            int at = his.indexOf("all");
            out.addAll(at < 0 ? 0 : at + 1, extra);
            if (!loggedOnce) {
               loggedOnce = true;
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 换招屏那排按系别筛补了洛克系 条数={} 词={} 洛克玩法={}（行高是他自己的 9 像素，我们一格没动）", new Object[]{out.size(), RocoTypeFilterWords.wordFor((String)extra.get(0)), SystemSwitches.rocoBattleSystem()});
            }

            cir.setReturnValue(out);
         }
      }
   }

   @Inject(
      method = {"capitalize(Ljava/lang/String;)Ljava/lang/String;"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private static void rocomon$capitalizeRocoWord(String id, CallbackInfoReturnable<String> cir) {
      String word = RocoTypeFilterWords.wordFor(id);
      if (word != null) {
         cir.setReturnValue(word);
      }

   }
}
