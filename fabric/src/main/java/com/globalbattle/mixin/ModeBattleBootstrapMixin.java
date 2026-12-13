package com.globalbattle.mixin;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.battles.runner.ShowdownService;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.globalbattle.config.ModeEffectsConfig;
import com.globalbattle.settings.ModePolicy;
import java.util.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value=BattleRegistry.class,remap=false)
public abstract class ModeBattleBootstrapMixin {
 @Redirect(method="startShowdown",at=@At(value="INVOKE",target="Lcom/cobblemon/mod/common/battles/runner/ShowdownService;startBattle(Lcom/cobblemon/mod/common/api/battles/model/PokemonBattle;[Ljava/lang/String;)V"),require=1)
 private void bootstrap(ShowdownService service,PokemonBattle battle,String[] messages) {
  List<String> output=new ArrayList<>(); boolean inserted=false;
  for(String line:messages) {
   output.add(line);
   if(!inserted && line.startsWith(">start ")) {
    output.add(">eval (()=>{battle.__gbRocoEnabled="+ModePolicy.roco(battle.getFormat())+";battle.__gbModeEffects="+ModeEffectsConfig.snapshot(battle,ModePolicy.roco(battle.getFormat()))+";const gate=battle.dex.conditions.get('rocosystemgate');if(gate.exists)gate.install(battle);})()");
    inserted=true;
   }
  }
  if(!inserted) throw new IllegalStateException("Missing Showdown >start boundary");
  service.startBattle(battle,output.toArray(String[]::new));
 }
}
