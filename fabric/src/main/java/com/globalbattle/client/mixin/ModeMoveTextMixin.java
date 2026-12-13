package com.globalbattle.client.mixin;
import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.globalbattle.client.ModeEffectsClient;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(MoveTemplate.class)
public abstract class ModeMoveTextMixin {
 @Inject(method="getDisplayName",at=@At("RETURN"),cancellable=true,remap=false)
 private void name(CallbackInfoReturnable<MutableComponent> cir){String s=ModeEffectsClient.text("moves",((MoveTemplate)(Object)this).getName(),"name");if(s!=null)cir.setReturnValue(Component.literal(s));}
 @Inject(method="getDescription",at=@At("RETURN"),cancellable=true,remap=false)
 private void desc(CallbackInfoReturnable<MutableComponent> cir){String s=ModeEffectsClient.text("moves",((MoveTemplate)(Object)this).getName(),"description");if(s!=null)cir.setReturnValue(Component.literal(s));}
 @Inject(method="getPower",at=@At("RETURN"),cancellable=true,remap=false)
 private void power(CallbackInfoReturnable<Double> cir){var r=ModeEffectsClient.row("moves",((MoveTemplate)(Object)this).getName());if(r!=null&&r.has("basePower"))cir.setReturnValue(r.get("basePower").getAsDouble());}
 @Inject(method="getAccuracy",at=@At("RETURN"),cancellable=true,remap=false)
 private void accuracy(CallbackInfoReturnable<Double> cir){var r=ModeEffectsClient.row("moves",((MoveTemplate)(Object)this).getName());if(r!=null&&r.has("accuracy"))cir.setReturnValue(r.get("accuracy").getAsDouble());}
 @Inject(method="getPriority",at=@At("RETURN"),cancellable=true,remap=false)
 private void priority(CallbackInfoReturnable<Integer> cir){var r=ModeEffectsClient.row("moves",((MoveTemplate)(Object)this).getName());if(r!=null&&r.has("priority"))cir.setReturnValue(r.get("priority").getAsInt());}
}
