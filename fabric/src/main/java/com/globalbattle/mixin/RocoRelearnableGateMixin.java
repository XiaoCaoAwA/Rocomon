package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.rules.RocoMoveGate;
import com.globalbattle.rules.ModeProfileResolver;
import com.globalbattle.rules.SystemSwitches;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Pokemon.class})
public abstract class RocoRelearnableGateMixin {
   @Inject(method="getAllAccessibleMoves()Ljava/util/Set;",at=@At("RETURN"),cancellable=true,remap=false,require=1)
   private void rocomon$bloodlinePool(CallbackInfoReturnable<java.util.Set<MoveTemplate>> cir) {
      Pokemon mon=(Pokemon)(Object)this;
      String id=com.globalbattle.rules.Bloodline.of(mon).move();
      if(id.isEmpty())return;
      MoveTemplate move=com.cobblemon.mod.common.api.moves.Moves.getByName(id);
      var pool=new java.util.LinkedHashSet<>(cir.getReturnValue());
      if(SystemSwitches.rocoBattleSystem()){
         if(!RocoMoveGate.blocked(move))pool.add(move);
      }else if(com.globalbattle.rules.Bloodline.exclusive(mon,id))pool.remove(move);
      cir.setReturnValue(pool);
   }

   @Inject(
      method = {"getRelearnableMoves()Ljava/lang/Iterable;"},
      at = @At("RETURN"),
      cancellable = true,
      remap = false,
      require = 0
   )
   private void rocomon$hideBlockedRelearnables(CallbackInfoReturnable<Iterable<MoveTemplate>> cir) {
      Iterable<MoveTemplate> got = (Iterable)cir.getReturnValue();
      if (got != null) {
         Pokemon pokemon = (Pokemon)(Object)this;
         ModeProfileResolver.Mode mode = SystemSwitches.rocoBattleSystem()
               ? ModeProfileResolver.Mode.ROCO : ModeProfileResolver.Mode.POKEMON;
         var profile = pokemon.getSpecies() == null ? null
               : ModeProfileResolver.get(pokemon.getSpecies().getResourceIdentifier().getPath(), mode);
         if (mode == ModeProfileResolver.Mode.POKEMON && pokemon.getForm() != null && pokemon.getSpecies() != null) {
            String base = pokemon.getSpecies().getResourceIdentifier().getPath();
            String form = pokemon.getForm().getName();
            String formId = base.equals("lifangren") && form.equalsIgnoreCase("Guoshi") ? "guoshilifangren"
                  : base.equals("xueyingwawa") && form.equalsIgnoreCase("Shuiling") ? "shuilingxueyingwawa" : null;
            if (formId != null) profile = ModeProfileResolver.get(formId, mode);
         }
         java.util.Set<String> allowed = profile == null ? java.util.Set.of()
               : new java.util.HashSet<>(profile.moves());
         if(mode==ModeProfileResolver.Mode.ROCO && !allowed.isEmpty()){
            String bonus=com.globalbattle.rules.Bloodline.of(pokemon).move();
            if(!bonus.isEmpty())allowed.add(bonus);
         }
         List<MoveTemplate> kept = new ArrayList();
         boolean blockedAny = false;

         for(MoveTemplate t : got) {
            if (t != null) {
               String id = t.getName() == null ? "" : t.getName().toLowerCase(java.util.Locale.ROOT);
               if ((profile != null && !allowed.isEmpty() && !allowed.contains(id)) || RocoMoveGate.blocked(t)) {
                  blockedAny = true;
                  RocoMoveGate.noteBlocked("回忆候选表", t.getName());
               } else {
                  kept.add(t);
               }
            }
         }

         if (blockedAny) {
            cir.setReturnValue(kept);
         }

      }
   }
}

