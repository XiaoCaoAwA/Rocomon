package com.globalbattle.mixin;

import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.rules.SystemSwitches;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({StructureTemplateManager.class})
public class MsdStructureTemplateBanMixin {
   private static final Set<String> LOGGED = ConcurrentHashMap.newKeySet();
   private static final AtomicInteger BLOCKED = new AtomicInteger();

   @Inject(
      method = {"getTemplate"},
      at = @At("HEAD"),
      cancellable = true
   )
   private void globalbattle$blockMsdTemplates(ResourceLocation id, CallbackInfoReturnable<Object> cir) {
      if (id != null && "mega_showdown".equals(id.getNamespace())) {
         if (!SystemSwitches.rocoBattleSystem()) {
            if (BLOCKED.get() == 0 && LOGGED.add("off")) {
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克玩法闸=关 结构模板不再屏蔽（极巨菇/矿石照常生成）");
            }

         } else {
            int n = BLOCKED.incrementAndGet();
            if (n <= 8 && LOGGED.add(id.getPath())) {
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 结构模板已屏蔽 {}（第 {} 次拦截）", id, n);
            }

            cir.setReturnValue(Optional.empty());
         }
      }
   }
}
