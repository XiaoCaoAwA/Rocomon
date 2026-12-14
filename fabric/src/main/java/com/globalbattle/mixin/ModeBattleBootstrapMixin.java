package com.globalbattle.mixin;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.battles.runner.ShowdownService;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.globalbattle.battle.RocoGateSync;
import com.cobblemon.mod.common.battles.runner.graal.GraalShowdownService;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value=BattleRegistry.class,remap=false)
public abstract class ModeBattleBootstrapMixin {
 @Redirect(method="startShowdown",at=@At(value="INVOKE",target="Lcom/cobblemon/mod/common/battles/runner/ShowdownService;startBattle(Lcom/cobblemon/mod/common/api/battles/model/PokemonBattle;[Ljava/lang/String;)V"),require=1)
 private void bootstrap(ShowdownService service,PokemonBattle battle,String[] messages) {
  service.startBattle(battle, RocoGateSync.bootstrap(battle, messages, service instanceof GraalShowdownService));
 }
}
