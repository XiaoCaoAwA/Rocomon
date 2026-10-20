package com.globalbattle.mixin;

import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.ban.GimmickContent;
import com.globalbattle.rules.SystemSwitches;
import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({RecipeManager.class})
public class GimmickRecipeBanMixin {
   @ModifyVariable(
      method = {"apply(Ljava/util/Map;Lnet/minecraft/resource/ResourceManager;Lnet/minecraft/util/profiler/Profiler;)V"},
      at = @At("HEAD"),
      argsOnly = true
   )
   private Map<ResourceLocation, JsonElement> globalbattle$stripGimmickRecipes(Map<ResourceLocation, JsonElement> recipes) {
      if (!SystemSwitches.rocoBattleSystem()) {
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克玩法闸=关 变身联动配方不再剔除（{} 条原样保留）", recipes.size());
         return recipes;
      } else {
         List<ResourceLocation> cut = new ArrayList();

         for(ResourceLocation id : recipes.keySet()) {
            if (GimmickContent.isBannedRecipe(id)) {
               cut.add(id);
            }
         }

         if (cut.isEmpty()) {
            GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 合成屏蔽 命中=0 条（清单 {} 条，读入配方 {} 条）—— MSD 的配方命名大概变了，重跑 _probe/gen_gimmick_ban.py", GimmickContent.bannedRecipeCount(), recipes.size());
            return recipes;
         } else {
            Map<ResourceLocation, JsonElement> kept = new LinkedHashMap(recipes.size());

            for(Map.Entry<ResourceLocation, JsonElement> e : recipes.entrySet()) {
               if (!GimmickContent.isBannedRecipe((ResourceLocation)e.getKey())) {
                  kept.put((ResourceLocation)e.getKey(), (JsonElement)e.getValue());
               }
            }

            List<String> sample = new ArrayList(6);

            for(int i = 0; i < Math.min(6, cut.size()); ++i) {
               sample.add(String.valueOf(cut.get(i)));
            }

            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 合成屏蔽 剔除={} 条变身联动配方 读入={} 剩余={} 样例={}", new Object[]{cut.size(), recipes.size(), kept.size(), sample});
            return kept;
         }
      }
   }
}
