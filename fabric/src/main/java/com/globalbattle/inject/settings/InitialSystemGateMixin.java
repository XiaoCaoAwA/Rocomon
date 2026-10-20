package com.globalbattle.inject.settings;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.globalbattle.settings.BattleSystemAccess;
import java.util.ArrayList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"com.cobblemon.mod.common.battles.runner.graal.GraalShowdownService", "com.cobblemon.mod.common.battles.runner.socket.SocketShowdownService"},
   remap = false
)
public abstract class InitialSystemGateMixin {
   @Inject(
      method = {"startBattle"},
      at = @At("HEAD"),
      remap = false
   )
   private void rocomon$gate(PokemonBattle var1, String[] var2, CallbackInfo var3) {
      for(int var4 = 0; var4 < var2.length; ++var4) {
         ArrayList var5 = new ArrayList();
         boolean var6 = false;

         for(String var10 : var2[var4].split("\n", -1)) {
            var5.add(var10);
            if (!var6 && var10.startsWith(">start ")) {
               var5.add(">eval void(battle.__gbRocoEnabled=" + BattleSystemAccess.enabled(var1) + ")");
               var6 = true;
            }
         }

         if (var6) {
            var2[var4] = String.join("\n", var5);
            return;
         }
      }

   }
}
