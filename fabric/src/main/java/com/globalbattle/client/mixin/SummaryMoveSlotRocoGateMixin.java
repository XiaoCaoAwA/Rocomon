package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.client.gui.summary.widgets.screens.moves.MovesWidget;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.rules.RocoMoveGate;
import com.globalbattle.rules.SystemSwitches;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({MovesWidget.class})
public class SummaryMoveSlotRocoGateMixin {
   private static int rocomon$logged = 0;

   @org.spongepowered.asm.mixin.injection.Redirect(method="<init>",at=@At(value="INVOKE",target="Lcom/cobblemon/mod/common/api/moves/MoveSet;getMovesWithNulls()Ljava/util/List;"),remap=false,require=0)
   private List<Move> rocomon$visibleMoves(com.cobblemon.mod.common.api.moves.MoveSet set,int x,int y,com.cobblemon.mod.common.client.gui.summary.Summary summary){
      if(SystemSwitches.rocoBattleSystem())return set.getMovesWithNulls();
      var list=new ArrayList<>(set.getMovesWithNulls());
      list.replaceAll(m->m!=null && com.globalbattle.rules.Bloodline.exclusive(summary.getSelectedPokemon$common(),m.getName())?null:m);
      return list;
   }

   @ModifyVariable(
      method = {"<init>(IILcom/cobblemon/mod/common/client/gui/summary/Summary;)V"},
      at = @At("LOAD"),
      name = {"$this$mapTo$iv$iv"},
      remap = false,
      require = 0
   )
   private Iterable<?> rocomon$dropRocoOnlySlots(Iterable<?> slots) {
      if (slots != null && !SystemSwitches.rocoBattleSystem()) {
         List<Object> kept = new ArrayList();
         List<String> gone = new ArrayList();

         for(Object o : slots) {
            String id = null;
            if (o instanceof Move) {
               MoveTemplate t = ((Move)o).getTemplate();
               if (t != null) {
                  id = t.getName();
               }
            }

            if (id != null && RocoMoveGate.blockedByName(id)) {
               gone.add(id);
               kept.add(null);
            } else {
               kept.add(o);
            }
         }

         if (rocomon$logged < 3) {
            ++rocomon$logged;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 详情页那栏按池子摘招 摘掉={} 格子={} 空格={} 摘掉的是={} 洛克玩法={}", new Object[]{gone.size(), kept.size(), gone.size(), String.join(",", gone), SystemSwitches.rocoBattleSystem()});
         }

         return (Iterable<?>)(gone.isEmpty() ? slots : kept);
      } else {
         return slots;
      }
   }
}
