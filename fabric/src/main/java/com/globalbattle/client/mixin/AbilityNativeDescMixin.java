package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.abilities.AbilityTemplate;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.data.RocoScripts;
import com.globalbattle.rules.SystemSwitches;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({AbilityTemplate.class})
public abstract class AbilityNativeDescMixin {
   private static boolean loggedOnce;

   @Inject(
      method = {"getDescription()Ljava/lang/String;"},
      at = @At("RETURN"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private void rocomon$useNativeDesc(CallbackInfoReturnable<String> cir) {
      if (!SystemSwitches.rocoBattleSystem()) {
         AbilityTemplate self = (AbilityTemplate)(Object)this;
         String name = self.getName();
         if (name != null && !name.isEmpty()) {
            RocoScripts.AbilityMeta meta = RocoScripts.ability(name);
            if ("wuyouwulv".equalsIgnoreCase(name) || (meta != null && meta.nativeDesc())) {
               String key = "cobblemon.ability." + name.toLowerCase(Locale.ROOT) + ".native.desc";
               String second = Component.translatable(key).getString();
               if (second != null && !second.isEmpty() && !key.equals(second)) {
                  if (!loggedOnce) {
                     loggedOnce = true;
                     GlobalBattleCoreMod.LOGGER.info("[Rocomon] 关着洛克玩法时特性说明换成第二句 例={} 键={}（哪几枚换由脚本里那行 rocoNativeDesc 声明；开着玩法照旧是百科那一句）", name, key);
                  }

                  cir.setReturnValue(second);
               }
            }
         }
      }
   }
}

