package com.globalbattle.mixin;

import com.cobblemon.mod.common.battles.BagItems;
import com.cobblemon.mod.common.item.battle.BagItemLike;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.rules.SystemSwitches;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({BagItems.class})
public abstract class BattleBagItemBanMixin {
   private static boolean globalbattle$logged;
   private static boolean globalbattle$loggedOff;

   @Inject(
      method = {"getConvertibleForStack"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void globalbattle$noBattleItems(ItemStack stack, CallbackInfoReturnable<BagItemLike> cir) {
      if (!SystemSwitches.rocoBattleSystem()) {
         if (!globalbattle$loggedOff) {
            globalbattle$loggedOff = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克玩法闸=关 战斗内道具交回原生");
         }

      } else {
         if (!globalbattle$logged) {
            globalbattle$logged = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 战斗内道具已禁用（BagItems.getConvertibleForStack 一律返回 null，道具菜单与道具指令一起不认）");
         }

         cir.setReturnValue(null);
      }
   }
}
