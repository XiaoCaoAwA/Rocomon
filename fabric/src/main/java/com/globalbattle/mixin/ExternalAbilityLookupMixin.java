package com.globalbattle.mixin;
import com.cobblemon.mod.common.api.abilities.*;
import com.globalbattle.config.ModeEffectsConfig;
import java.util.concurrent.ConcurrentHashMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=Abilities.class,remap=false)
public abstract class ExternalAbilityLookupMixin {
 private static final ConcurrentHashMap<String,AbilityTemplate> rocomon$external=new ConcurrentHashMap<>();
 @Inject(method="get",at=@At("RETURN"),cancellable=true,require=1)
 private static void external(String id,CallbackInfoReturnable<AbilityTemplate> cir){
  if(cir.getReturnValue()==null&&ModeEffectsConfig.isCreated(id))cir.setReturnValue(rocomon$external.computeIfAbsent(id,key->new AbilityTemplate(key,(template,forced,priority)->new Ability(template,forced,priority),"cobblemon.ability."+key,"cobblemon.ability."+key+".desc")));
 }
}
