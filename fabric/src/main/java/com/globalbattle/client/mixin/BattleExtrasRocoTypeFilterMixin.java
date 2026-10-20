package com.globalbattle.client.mixin;

import com.globalbattle.GlobalBattleCoreMod;
import java.util.Locale;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"name.modid.client.BattleStatTabRenderer"}
)
public abstract class BattleExtrasRocoTypeFilterMixin {
   private static final String[] ROCOMON_TYPE_ORDER = new String[]{"normal", "fire", "water", "grass", "electric", "ice", "fighting", "poison", "ground", "flying", "psychic", "bug", "rock", "ghost", "dragon", "dark", "steel", "fairy", "roconormal", "rocograss", "rocofire", "rocowater", "rocolight", "rocoground", "rocoice", "rocodragon", "rocoelectric", "rocopoison", "rocobug", "rocofight", "rocofly", "rococute", "rocoghost", "rocodark", "rocomachine", "rocomagic"};
   private static boolean loggedIndex;

   @Inject(
      method = {"getTypeIndex(Ljava/lang/String;)I"},
      at = @At("RETURN"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private static void rocomon$typeIndex36(String name, CallbackInfoReturnable<Integer> cir) {
      if (name != null) {
         String want = name.toLowerCase(Locale.ROOT);
         if (want.equals("electric")) {
            cir.setReturnValue(4);
         } else if (want.equals("grass")) {
            cir.setReturnValue(3);
         } else if ((Integer)cir.getReturnValue() < 0) {
            for(int i = 0; i < ROCOMON_TYPE_ORDER.length; ++i) {
               if (ROCOMON_TYPE_ORDER[i].equals(want)) {
                  cir.setReturnValue(i);
                  if (!loggedIndex) {
                     loggedIndex = true;
                     GlobalBattleCoreMod.LOGGER.info("[Rocomon] battle-extras 取格表补到 36 项，{} → 第 {} 列（图集 1296×36，前 18 列官方、18..35 洛克）", want, i);
                  }

                  return;
               }
            }

         }
      }
   }

   @ModifyConstant(
      method = {"renderTypeIconScaled(Lnet/minecraft/class_332;IILjava/lang/String;FFI)V"},
      constant = {@Constant(
   intValue = 648
)},
      remap = false,
      require = 0
   )
   private static int rocomon$sheetWidth(int v) {
      return 1296;
   }
}
