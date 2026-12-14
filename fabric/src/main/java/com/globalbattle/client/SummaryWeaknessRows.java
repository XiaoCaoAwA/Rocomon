package com.globalbattle.client;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.rules.SystemSwitches;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class SummaryWeaknessRows {
    public static void draw(GuiGraphics g,Pokemon p){
        if(!RocoTypeMatchup.covers(p))return;
        try{
            var config=Class.forName("party.extras.config.PartyExtrasConfig");
            if(!config.getField("showWeaknessIcons").getBoolean(config.getMethod("get").invoke(null)))return;
        }catch(ReflectiveOperationException absent){return;}
        var groups=RocoTypeMatchup.compute(p);
        if(groups==null)return;
        int left=(g.guiWidth()-331)/2+6,y=(g.guiHeight()-161)/2+150;
        var font=Minecraft.getInstance().font;
        for(int i=0;i<2;i++){
            var types=i==0?groups.x4Weaknesses:groups.x2Weaknesses;
            if(types.isEmpty())continue;
            String label=i==0?(SystemSwitches.rocoBattleSystem()?"x3:":"x4:"):"x2:";
            g.drawString(font,label,left,y,i==0?0xFFFF5555:0xFFFFAA55,true);
            int x=left+font.width(label)+2;
            for(var type:types){
                if(x+9>left+65){y+=11;x=left+font.width(label)+2;}
                g.blit(RocoTypeSheet.SMALL,x,y,9,9,type.getTextureXMultiplier()*18,0,18,18,648,18);
                x+=10;
            }
            y+=11;
        }
    }
}
