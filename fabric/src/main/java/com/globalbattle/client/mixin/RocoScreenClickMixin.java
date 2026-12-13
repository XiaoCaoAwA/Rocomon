package com.globalbattle.client.mixin;
import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.client.battle.ClientBattle;
import com.cobblemon.mod.common.client.battle.SingleActionRequest;
import com.cobblemon.mod.common.client.gui.battle.BattleGUI;
import com.cobblemon.mod.common.client.gui.battle.subscreen.BattleGeneralActionSelection;
import com.cobblemon.mod.common.client.gui.battle.subscreen.BattleMoveSelection;
import com.cobblemon.mod.common.client.gui.battle.subscreen.BattleSwitchPokemonSelection;
import com.globalbattle.rules.SystemSwitches;
import com.globalbattle.client.RocoBattleUiState;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Screen.class)
public abstract class RocoScreenClickMixin {
 @Inject(method="method_25402(DDI)Z",at=@At("HEAD"),cancellable=true,remap=false,require=0)
 private void rocomon$click(double mx,double my,int button,CallbackInfoReturnable<Boolean> cir){
  if(!SystemSwitches.rocoBattleSystem()||button!=0||!((Object)this instanceof BattleGUI gui))return;
  int w=gui.width,h=gui.height,bw=Math.min(300,w/3),bh=44,gap=8,x=18,y=h-bh*2-gap-22;
  if(my<y||my>y+bh*2+gap||mx<x||mx>x+bw){RocoBattleUiState.close();return;}
  ClientBattle battle=CobblemonClient.INSTANCE.getBattle(); SingleActionRequest req=battle==null?null:battle.getFirstUnansweredRequest(); if(req==null)return;
  if(my<=y+bh&&mx>=x+bw/2+gap){RocoBattleUiState.panel(RocoBattleUiState.Panel.PARTY);gui.changeActionSelection(new BattleSwitchPokemonSelection(gui,req));cir.setReturnValue(true);return;}
  if(my<=y+bh&&mx<x+bw/2){RocoBattleUiState.panel(RocoBattleUiState.Panel.SKILLS);gui.changeActionSelection(new BattleMoveSelection(gui,req));cir.setReturnValue(true);return;}
  if(my>y+bh+gap){RocoBattleUiState.panel(RocoBattleUiState.Panel.BAG);gui.changeActionSelection(new BattleGeneralActionSelection(gui,req));cir.setReturnValue(true);}
 }
}
