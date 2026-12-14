package com.globalbattle.client.mixin;

import com.github.yajatkaul.mega_showdown.utils.KotlinHelper;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.RocoBattleUiState;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({KotlinHelper.class})
public class MsdGimmickIconHideMixin {
   private static boolean globalbattle$logged;
   private static boolean globalbattle$loggedRoco;
   private static boolean globalbattle$loggedMissing;

   @Inject(
      method = {"gimmikInfo"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void globalbattle$hideGimmickIcons(PoseStack matrices, ResourceLocation texture, Number x, Number y, Number width, Number height, float scale, CallbackInfo ci) {
      if (texture != null && texture.getPath().startsWith("roco")) {
         if (!globalbattle$loggedRoco) {
            globalbattle$loggedRoco = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克系的钛金徽章不画 id={}（甲方 2026-10-06 摘掉洛克属性钛金；这张图也已从包里摘掉）", texture);
         }

         ci.cancel();
      } else if (texture != null && !globalbattle$hasResource(texture)) {
         if (!globalbattle$loggedMissing) {
            globalbattle$loggedMissing = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 角标纹理查不到，这一格不画 id={}（洋红方块那条老病形的兜底；别人包的自定义系同样受保护）", texture);
         }

         ci.cancel();
      } else if (RocoBattleUiState.rocoDisplay()) {
         if (!globalbattle$logged) {
            globalbattle$logged = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] MSD 的钛金/极巨角标已屏蔽（gimmikInfo 直接返回，summary 与 PC 两个界面一起生效）");
         }

         ci.cancel();
      }
   }

   private static boolean globalbattle$hasResource(ResourceLocation id) {
      try {
         Minecraft client = Minecraft.getInstance();
         if (client == null) {
            return true;
         } else {
            Optional<Resource> res = client.getResourceManager().getResource(id);
            return res.isPresent();
         }
      } catch (RuntimeException var3) {
         return true;
      }
   }
}
