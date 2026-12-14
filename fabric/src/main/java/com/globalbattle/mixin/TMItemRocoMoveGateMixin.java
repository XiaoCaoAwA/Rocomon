package com.globalbattle.mixin;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.item.components.TMMoveComponent;
import com.cobblemon.mod.common.item.interactive.TechnicalMachineItem;
import com.globalbattle.rules.ModeLoadouts;
import com.globalbattle.rules.ModeMovePool;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(TechnicalMachineItem.class)
public abstract class TMItemRocoMoveGateMixin {
    @WrapMethod(method = "processInteraction", remap = false, require = 1)
    private boolean rocomon$teachTM(ServerPlayer player, PokemonEntity entity, ItemStack stack, Operation<Boolean> original) {
        var mon = entity.getPokemon();
        var move = TMMoveComponent.Companion.getTMMove(stack);
        if (!ModeMovePool.canTeachTM(player, mon, move)) return false;
        if (!ModeMovePool.managed(mon)) return original.call(player, entity, stack);
        if (entity.isBattleClone() || entity.getBattleId() != null || !entity.isAlive() || entity.isRemoved()
                || entity.level() != player.level() || stack.isEmpty()) return false;
        if (!mon.getForm().getMoves().tmLearnableMoves().contains(move)) return original.call(player, entity, stack);
        // Cobblemon checks the learnset and duplicates, consumes the TM and
        // writes to either an empty active slot or the bench on this page.
        return ModeLoadouts.withPage(mon, false, () -> original.call(player, entity, stack));
    }
}
