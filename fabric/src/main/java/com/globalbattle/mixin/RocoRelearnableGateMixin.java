package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.pokemon.moves.Learnset;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.rules.ModeMovePool;
import java.util.Set;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Pokemon.class)
public abstract class RocoRelearnableGateMixin {
    @Redirect(method = {"addExperience", "initializeMoveset"},
            at = @At(value = "INVOKE", target = "Lcom/cobblemon/mod/common/api/pokemon/moves/Learnset;getLevelUpMovesUpTo(I)Ljava/util/Set;", remap = false),
            remap = false, require = 3)
    private Set<MoveTemplate> rocomon$modeLevelMoves(Learnset learnset, int level) {
        return ModeMovePool.levelUpMoves((Pokemon)(Object)this, learnset, level);
    }

    // External learnsets may contain Roco skills too. Do not edit a shared
    // Cobblemon collection or remove an equipped legacy move from the Pokemon.
    @Inject(method = "getAllAccessibleMoves()Ljava/util/Set;", at = @At("RETURN"),
            cancellable = true, remap = false, require = 1)
    private void rocomon$filterSignatures(CallbackInfoReturnable<Set<MoveTemplate>> cir) {
        var available = cir.getReturnValue();
        if (available == null || available.stream().noneMatch(m -> com.globalbattle.rules.RocoMoveGate.signature(m.getName()))) return;
        var filtered = new java.util.LinkedHashSet<>(available);
        filtered.removeIf(m -> com.globalbattle.rules.RocoMoveGate.signature(m.getName()));
        cir.setReturnValue(filtered);
    }

    // getRelearnableMoves subtracts the equipped moves from this same set.
    @Inject(method = "getAllAccessibleMoves()Ljava/util/Set;", at = @At("HEAD"),
            cancellable = true, remap = false, require = 1)
    private void rocomon$modePool(CallbackInfoReturnable<Set<MoveTemplate>> cir) {
        Pokemon mon = (Pokemon)(Object)this;
        if (ModeMovePool.managed(mon))
            cir.setReturnValue(ModeMovePool.unlocked(mon, ModeMovePool.mode(mon)));
    }
}
