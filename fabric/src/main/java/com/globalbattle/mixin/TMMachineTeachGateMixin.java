package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.storage.PokemonStore;
import com.cobblemon.mod.common.block.tmmachine.TMMachineMenu;
import com.cobblemon.mod.common.item.components.TMMoveComponent;
import com.cobblemon.mod.common.net.messages.server.block.TMMachineTeachMovePacket;
import com.cobblemon.mod.common.net.serverhandling.block.TMMachineTeachMoveHandler;
import com.cobblemon.mod.common.util.PlayerExtensionsKt;
import com.globalbattle.rules.ModeLoadouts;
import com.globalbattle.rules.ModeMovePool;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(TMMachineTeachMoveHandler.class)
public abstract class TMMachineTeachGateMixin {
    @WrapMethod(method = "handle(Lcom/cobblemon/mod/common/net/messages/server/block/TMMachineTeachMovePacket;Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/server/level/ServerPlayer;)V", require = 1)
    private void rocomon$teachTM(TMMachineTeachMovePacket packet, MinecraftServer server, ServerPlayer player, Operation<Void> original) {
        PokemonStore<?> store = packet.isParty() ? PlayerExtensionsKt.party(player) : PlayerExtensionsKt.pc(player);
        var mon = store.get(packet.getUuid());
        var move = packet.getMoveTemplate();
        if (mon == null || !ModeMovePool.canTeachTM(player, mon, move)) return;
        if (!ModeMovePool.managed(mon)) {
            original.call(packet, server, player);
            return;
        }
        // Do not switch an inactive page for a stale menu or a mismatched TM.
        if (!(player.containerMenu instanceof TMMachineMenu menu) || menu.getInventory() == null
                || menu.getCarried().isEmpty() || !ItemStack.matches(menu.getCarried(), packet.getHeldStack())
                || !move.equals(TMMoveComponent.Companion.getTMMove(menu.getCarried()))
                || !mon.getForm().getMoves().tmLearnableMoves().contains(move)) return;
        ModeLoadouts.withPage(mon, false, () -> original.call(packet, server, player));
    }
}
