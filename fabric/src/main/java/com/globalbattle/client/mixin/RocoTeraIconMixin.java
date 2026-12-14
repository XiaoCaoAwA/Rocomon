package com.globalbattle.client.mixin;

import com.globalbattle.client.RocoBattleUiState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="com.github.yajatkaul.mega_showdown.utils.KotlinHelper",remap=false)
public abstract class RocoTeraIconMixin {
    @Inject(method="gimmikInfo",at=@At("HEAD"),cancellable=true,remap=false,require=0)
    private void rocomon$hideTera(PoseStack pose,ResourceLocation icon,Number x,Number y,Number w,Number h,float scale,CallbackInfo ci){
        if(icon!=null && icon.getPath().startsWith("textures/gui/summary/tera_types/") && RocoBattleUiState.rocoDisplay())ci.cancel();
    }
}
