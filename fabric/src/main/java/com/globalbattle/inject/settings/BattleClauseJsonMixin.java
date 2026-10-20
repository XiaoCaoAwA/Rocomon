package com.globalbattle.inject.settings;

import com.cobblemon.mod.common.battles.BattleFormat;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {BattleFormat.class},
   remap = false
)
public abstract class BattleClauseJsonMixin {
   @Inject(
      method = {"toFormatJSON"},
      at = @At("RETURN"),
      cancellable = true,
      remap = false
   )
   private void rocomon$stripMarker(CallbackInfoReturnable<String> var1) {
      JsonObject var2 = JsonParser.parseString((String)var1.getReturnValue()).getAsJsonObject();
      JsonArray var3 = var2.getAsJsonArray("ruleset");
      if (var3 != null) {
         for(int var4 = var3.size() - 1; var4 >= 0; --var4) {
            String var5 = var3.get(var4).getAsString();
            if (var5.equals("Rocomon Roco Clause") || var5.equals("Rocomon Pokemon Mode")) {
               var3.remove(var4);
            }
         }

         var1.setReturnValue(var2.toString());
      }
   }
}
