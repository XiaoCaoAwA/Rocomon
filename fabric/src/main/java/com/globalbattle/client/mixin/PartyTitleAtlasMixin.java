package com.globalbattle.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets="party.extras.cobblemon.client.tooltip.TooltipRenderer",remap=false)
public abstract class PartyTitleAtlasMixin {
    @ModifyConstant(method="renderTypeIcon",constant=@Constant(intValue=324),require=0,remap=false)
    private static int rocomon$titleAtlas(int width){return 648;}
}
