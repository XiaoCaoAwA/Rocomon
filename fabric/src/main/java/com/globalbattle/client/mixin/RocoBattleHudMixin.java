package com.globalbattle.client.mixin;
import com.globalbattle.client.EnergyClientState;
import com.globalbattle.client.RocoBattleUiState;
import com.globalbattle.rules.SystemSwitches;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.client.battle.ClientBattle;
import com.cobblemon.mod.common.client.battle.SingleActionRequest;
import com.cobblemon.mod.common.client.gui.battle.BattleGUI;
import com.cobblemon.mod.common.client.gui.battle.subscreen.BattleMoveSelection;
import com.cobblemon.mod.common.client.gui.battle.subscreen.BattleSwitchPokemonSelection;
import com.cobblemon.mod.common.client.gui.battle.subscreen.BattleGeneralActionSelection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="com.cobblemon.mod.common.client.gui.battle.BattleGUI", remap=false)
public abstract class RocoBattleHudMixin {
 @Inject(method="method_25402(DDI)Z",at=@At("HEAD"),cancellable=true,remap=false,require=0)
 private void rocomon$click(double mx,double my,int button,CallbackInfoReturnable<Boolean> cir){
  if(!SystemSwitches.rocoBattleSystem()||button!=0)return;
  BattleGUI gui=(BattleGUI)(Object)this;
  int w=Minecraft.getInstance().getWindow().getGuiScaledWidth(),h=Minecraft.getInstance().getWindow().getGuiScaledHeight();
  int bw=Math.min(300,w/3),bh=44,gap=8,x=18,y=h-bh*2-gap-22;
  ClientBattle battle=CobblemonClient.INSTANCE.getBattle();
  SingleActionRequest req=battle==null?null:battle.getFirstUnansweredRequest();
  if(req==null)return;
  if(my>=y&&my<=y+bh&&mx>=x+bw/2+gap&&mx<=x+bw){gui.changeActionSelection(new BattleSwitchPokemonSelection(gui,req));cir.setReturnValue(true);return;}
  if(my>=y&&my<=y+bh&&mx>=x&&mx<=x+bw/2){gui.changeActionSelection(new BattleMoveSelection(gui,req));cir.setReturnValue(true);}
  if(my>=y+bh+gap&&my<=y+bh*2+gap&&mx>=x&&mx<=x+bw){gui.changeActionSelection(new BattleGeneralActionSelection(gui,req));cir.setReturnValue(true);}
 }
 @Inject(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At("HEAD"),cancellable=true,remap=false,require=0)
 private void rocomon$render(GuiGraphics g,int mouseX,int mouseY,float delta,CallbackInfo ci){
  // 已移除旧的方块式洛克 HUD，使用 Cobblemon 原生战斗 UI。
  if (SystemSwitches.rocoBattleSystem()) return;
  if (!SystemSwitches.rocoBattleSystem()) {
  int w=g.guiWidth(),h=g.guiHeight(),bw=Math.min(300,w/3),bh=44,gap=8,x=18,y=h-bh*2-gap-22;
  info(g,18,18,bw,"雪影娃娃","264/264",0xFF13C94A); info(g,w-bw-18,18,bw,"恶魔狼","",0xFFE53935);
  button(g,x,y,bw/2,bh,"战斗",0xFFE63F55); button(g,x+bw/2+gap,y,bw/2,bh,"队伍",0xFF35C95A);
  button(g,x,y+bh+gap,bw/2,bh,"捕捉",0xFFFFC52E); button(g,x+bw/2+gap,y+bh+gap,bw/2,bh,"逃走",0xFF36BFEA);
  skill(g,18,h-170,220,"防御"); skill(g,250,h-170,220,"风吹雪"); skill(g,18,h-115,220,"霜降");
  int e=EnergyClientState.ours().energy(),m=Math.max(1,EnergyClientState.ours().max()); skill(g,250,h-115,220,"聚能 "+e+"/"+m);
  if(RocoBattleUiState.panel()==RocoBattleUiState.Panel.SKILLS) panel(g,18,100,300,260,"技能",new String[]{"防御","风吹雪","霜降","聚能"});
  if(RocoBattleUiState.panel()==RocoBattleUiState.Panel.PARTY) panel(g,18,100,300,330,"队伍",new String[]{"雪影娃娃","精灵1","精灵2","精灵3","精灵4","精灵5"});
  if(RocoBattleUiState.panel()==RocoBattleUiState.Panel.BAG) panel(g,18,100,300,260,"背包",new String[]{"精灵球","回复药","状态药","其他道具"});
  ci.cancel();
  }
 }
 private static void info(GuiGraphics g,int x,int y,int w,String n,String hp,int c){g.fill(x,y,x+w,y+68,0xE83D4654);g.fill(x,y,x+w,y+5,c);g.fill(x+12,y+42,x+w-12,y+54,0xFF20322D);if(!hp.isEmpty()){g.fill(x+12,y+42,x+w-12,y+54,c);g.drawString(Minecraft.getInstance().font,Component.literal(hp),x+w/2-20,y+27,0xFFFFFFFF);}g.drawString(Minecraft.getInstance().font,Component.literal(n),x+16,y+12,0xFFFFFFFF);}
 private static void button(GuiGraphics g,int x,int y,int w,int h,String t,int c){g.fill(x,y,x+w,y+h,0xFF30343A);g.fill(x,y,x+w,y+4,0xFF45A7D0);g.fill(x+w-6,y+4,x+w,y+h,c);g.drawString(Minecraft.getInstance().font,Component.literal(t),x+18,y+15,0xFFFFFFFF);}
 private static void skill(GuiGraphics g,int x,int y,int w,String t){g.fill(x,y,x+w,y+46,0xFF28647F);g.fill(x,y,x+w,y+4,0xFF6EC2E2);g.fill(x+w-44,y+8,x+w-10,y+38,0xFF9BBBEF);g.drawString(Minecraft.getInstance().font,Component.literal(t),x+20,y+15,0xFFFFFFFF);g.drawString(Minecraft.getInstance().font,Component.literal("+ 1"),x+w-37,y+17,0xFF182034);}
 private static void panel(GuiGraphics g,int x,int y,int w,int h,String title,String[] rows){g.fill(x,y,x+w,y+h,0xD92D4052);g.fill(x,y,x+w,y+5,0xFF6EC2E2);g.drawString(Minecraft.getInstance().font,Component.literal(title),x+18,y+16,0xFFFFFFFF);int yy=y+48;for(String row:rows){g.fill(x+12,yy,x+w-12,yy+34,0xFF4A87A2);g.drawString(Minecraft.getInstance().font,Component.literal(row),x+26,yy+11,0xFFFFFFFF);yy+=40;}}
}
