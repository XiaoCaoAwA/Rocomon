package com.globalbattle.client.mixin;
import com.cobblemon.mod.common.api.abilities.AbilityTemplate;
import com.globalbattle.client.ModeEffectsClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=AbilityTemplate.class,priority=900)
public abstract class ModeAbilityTextMixin {
 @Inject(method="getDisplayName",at=@At("RETURN"),cancellable=true,remap=false)
 private void name(CallbackInfoReturnable<String> cir){String s=ModeEffectsClient.text("abilities",((AbilityTemplate)(Object)this).getName(),"name");if(s!=null)cir.setReturnValue(s);}
 @Inject(method="getDescription",at=@At("RETURN"),cancellable=true,remap=false)
 private void desc(CallbackInfoReturnable<String> cir){String s=ModeEffectsClient.text("abilities",((AbilityTemplate)(Object)this).getName(),"description");if(s!=null)cir.setReturnValue(s);}
}
