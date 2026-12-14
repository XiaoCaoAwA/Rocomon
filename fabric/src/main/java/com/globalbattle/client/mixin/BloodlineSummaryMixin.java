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
        int tile = switch (b.type()) {
            case "rocolight" -> 0;
            case "rocograss" -> 1;
            case "rocofire" -> 2;
            case "rocowater" -> 3;
            case "rocoice" -> 4;
            case "rocoelectric" -> 5;
            case "roconormal" -> 6;
            case "rocodragon" -> 7;
            case "rocoghost" -> 8;
            case "rococute" -> 9;
            case "rocopoison" -> 10;
            case "rocodark" -> 11;
            case "rocofight" -> 12;
            case "rocobug" -> 13;
            case "rocomachine" -> 14;
            case "rocomagic" -> 15;
            case "rocoground" -> 16;
            case "rocofly" -> 17;
            case "rare" -> 18;
            case "polluted" -> 19;
            default -> -1;
        };
        if (tile < 0) return;
        int x=(g.guiWidth()-331)/2+58,y=(g.guiHeight()-161)/2+84;
        g.pose().pushPose();
        g.pose().translate(x,y,2001);
        if(tile>=18)g.blit(ResourceLocation.fromNamespaceAndPath("rocomon","textures/gui/bloodline_special.png"),0,0,16,15,(tile-18)*32,0,32,32,64,32);
        else g.blit(ResourceLocation.fromNamespaceAndPath("rocomon","textures/gui/bloodline.png"),0,0,16,15,(tile % 6) * 32,(tile / 6) * 32,32,32,192,96);
        g.pose().popPose();
        if(mx>=x && mx<x+16 && my>=y && my<y+15){
            var title=tile>=18?Component.translatable("rocomon.bloodline."+b.type()).withStyle(net.minecraft.ChatFormatting.GOLD):Component.literal("血脉 · ").append(Component.translatable("cobblemon.type."+b.type())).append("系").withStyle(net.minecraft.ChatFormatting.GOLD);
            var skill=tile==19?Component.literal("净化可从当前配招中保留一招"):b.move().isEmpty()?Component.literal("暂无额外招式"):Component.literal("可额外学习 ").append(Component.translatable("cobblemon.move."+b.move()));
            g.pose().pushPose();
            g.pose().translate(0,0,2002);
            var lines = new java.util.ArrayList<Component>();
            lines.add(title);
            lines.add(skill);
            if(tile==18)lines.add(Component.literal("用奇异血脉秘药刷新，更换血脉时失去赠招"));
            if(!b.canUseWish())lines.add(Component.literal("该血脉不能使用愿力魔法").withStyle(net.minecraft.ChatFormatting.RED));
            g.renderComponentTooltip(Minecraft.getInstance().font,lines,mx,my);
            g.pose().popPose();
        }
    }
}
