package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.client.gui.summary.Summary;
import com.globalbattle.rules.Bloodline;
import com.globalbattle.rules.SystemSwitches;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=Summary.class,priority=1200)
public abstract class BloodlineSummaryMixin {
    @Inject(method="isHoveringTeraTypeIcon(IIII)Z",at=@At("HEAD"),cancellable=true,remap=false,require=0)
    private void rocomon$hideTeraHover(int x,int y,int a,int b,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir){
        if(SystemSwitches.rocoBattleSystem())cir.setReturnValue(false);
    }

    @Inject(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At("TAIL"),remap=false,require=1)
    private void rocomon$drawBloodline(GuiGraphics g,int mx,int my,float delta,CallbackInfo ci){

        var p=((Summary)(Object)this).getSelectedPokemon$common();
        if(p==null)return;
        com.globalbattle.client.SummaryWeaknessRows.draw(g,p);
        if(!SystemSwitches.rocoBattleSystem())return;
        var b=Bloodline.of(p);
        int uv=switch(b.type()){
            case "rocograss" -> 0;
            case "roconormal" -> 57;
            case "rocodragon" -> 113;
            case "rocoelectric" -> 169;
            case "rocoghost" -> 226;
            case "rocofire" -> 59*512;
            case "rococute" -> 59*512+57;
            case "rocopoison" -> 59*512+169;
            case "rocodark" -> 57*512+226;
            case "rocowater" -> 117*512;
            case "rocofight" -> 117*512+57;
            case "rocobug" -> 116*512+170;
            case "rocomachine" -> 114*512+227;
            case "rocolight" -> 174*512;
            case "rocoice" -> 175*512+56;
            case "rocomagic" -> 175*512+113;
            case "rocoground" -> 174*512+169;
            case "rocofly" -> 173*512+226;
            default -> -1;
        };
        if(uv<0)return;
        int x=(g.guiWidth()-331)/2+58,y=(g.guiHeight()-161)/2+84;
        g.pose().pushPose();
        g.pose().translate(x,y,2001);
        g.blit(ResourceLocation.fromNamespaceAndPath("rocomon","textures/gui/bloodline.png"),0,0,16,15,uv%512,uv/512,55,56,512,256);
        g.pose().popPose();
        if(mx>=x && mx<x+16 && my>=y && my<y+15){
            var title=Component.literal("血脉 · ").append(Component.translatable("cobblemon.type."+b.type())).append("系").withStyle(net.minecraft.ChatFormatting.GOLD);
            var skill=b.move().isEmpty()?Component.literal("暂无额外招式"):Component.literal("可额外学习 ").append(Component.translatable("cobblemon.move."+b.move()));
            g.pose().pushPose();
            g.pose().translate(0,0,2002);
            g.renderComponentTooltip(Minecraft.getInstance().font,java.util.List.of(title,skill),mx,my);
            g.pose().popPose();
        }
    }
}
