package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.client.gui.summary.widgets.screens.moves.MoveSwapScreen;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.rules.RocoMoveGate;
import java.util.Iterator;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=MoveSwapScreen.class,priority=1200)
public class PartyExtrasMoveSwapGateMixin {
   @Inject(method="populateCategorizedMoves",at=@At("HEAD"),remap=false,require=0,cancellable=true)
   private void rocomon$rocoSections(MoveSwapScreen pane,List<MoveSwapScreen.MoveSlot> slots,Pokemon mon,CallbackInfo ci){
      if(!com.globalbattle.rules.SystemSwitches.rocoBattleSystem() || mon==null)return;
      if(com.globalbattle.rules.Pollution.isPolluted(mon)){ci.cancel();return;}
      try {
         Class<?> tracker=Class.forName("party.extras.cobblemon.client.MoveSwapCategoryTracker");
         var separator=tracker.getMethod("addSeparator",int.class,String.class,int.class);
         var mark=tracker.getMethod("markAsSeparatorSlot",Object.class);
         var filter=tracker.getMethod("isMoveTypeAllowed",com.cobblemon.mod.common.api.moves.MoveTemplate.class);
         var blood=com.globalbattle.rules.Bloodline.of(mon).move();
         var rows=new java.util.ArrayList<MoveSwapScreen.MoveSlot>();
         var stones=new java.util.ArrayList<MoveSwapScreen.MoveSlot>();
         var seen=new java.util.HashSet<String>();
         MoveSwapScreen.MoveSlot bonus=null;
         for(var slot:slots){
            var move=slot.getMove();
            if(move==null){rows.add(slot);continue;}
            if(RocoMoveGate.blocked(move)||!seen.add(move.getName())||!Boolean.TRUE.equals(filter.invoke(null,move)))continue;
            if(move.getName().equals(blood))bonus=slot;
            else if(com.globalbattle.rules.StoneMoves.listed(mon,move.getName())){
               if(com.globalbattle.rules.ModeMovePool.allowed(mon,true,move.getName()))stones.add(slot);
            }
            else rows.add(slot);
         }
         for(String title:List.of("血脉招式","技能石招式")){
            boolean first=title.equals("血脉招式");
            var header=new MoveSwapScreen.MoveSlot(pane,null,0,mon);
            separator.invoke(null,rows.size(),title,first?0xFFCB54:0x62D9E7);
            mark.invoke(null,header);
            rows.add(header);
            if(first && bonus!=null)rows.add(bonus);
            if(!first)rows.addAll(stones);
         }
         for(var row:rows)pane.addEntry(row);
         ci.cancel();
      }catch(ReflectiveOperationException ex){
         com.globalbattle.GlobalBattleCoreMod.LOGGER.warn("Unable to build Roco move groups",ex);
      }
   }

   @Inject(
      method = {"populateCategorizedMoves"},
      at = @At("TAIL"),
      remap = false,
      require = 0
   )
   private void rocomon$dropOffSideCandidates(MoveSwapScreen pane, List<?> slots, Pokemon mon, CallbackInfo ci) {
      if (slots != null && !slots.isEmpty()) {
         Iterator<?> it = slots.iterator();

         while(it.hasNext()) {
            Object o = it.next();

            try {
               MoveSwapScreen.MoveSlot slot = (MoveSwapScreen.MoveSlot)o;
               if (RocoMoveGate.blocked(slot.getMove())) {
                  RocoMoveGate.noteBlocked("换招候选表", slot.getMove().getName());
                  it.remove();
               }
            } catch (Throwable var8) {
            }
         }

      }
   }
}
