package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.storage.PokemonStore;
import com.cobblemon.mod.common.api.storage.pc.link.PCLinkManager;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.net.messages.server.BenchMovePacket;
import com.cobblemon.mod.common.net.serverhandling.storage.BenchMoveHandler;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.util.PlayerExtensionsKt;
import com.globalbattle.rules.ModeLoadouts;
import com.globalbattle.rules.ModeMovePool;
import com.globalbattle.settings.PlayerModes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BenchMoveHandler.class)
public abstract class BenchMoveHiddenSlotMixin {
    @Inject(target = @Desc(value = "handle", args = {BenchMovePacket.class, MinecraftServer.class, ServerPlayer.class}),
            at = @At("HEAD"), remap = false, require = 1, cancellable = true)
    private void rocomon$validateSwap(BenchMovePacket packet, MinecraftServer server, ServerPlayer player, CallbackInfo ci) {
        PokemonStore<?> store = packet.isParty() ? PlayerExtensionsKt.party(player) : PCLinkManager.INSTANCE.getPC(player);
        if (store == null) return; // Cobblemon handles a stale PC link.
        Pokemon mon = store.get(packet.getUuid());
        var next = packet.getNewMove();
        if (mon != null && next != null && com.globalbattle.rules.RocoMoveGate.signature(next.getName())) {
            mon.getMoveSet().update();
            ci.cancel();
            return;
        }
        if (!ModeMovePool.managed(mon)) return;
        boolean inBattle = BattleRegistry.getBattleByParticipatingPlayer(player) != null;
        boolean roco = PlayerModes.roco(player.getUUID());
        if (!inBattle) ModeLoadouts.apply(mon, roco);
        if (inBattle || (roco && com.globalbattle.rules.Pollution.isPolluted(mon)) || (next != null && !ModeMovePool.unlocked(mon, roco).contains(next))) {
            mon.getMoveSet().update(); // Undo client prediction on stale and rejected packets.
            ci.cancel();
        }
        // The native handler still checks the exact previous move, actual slot
        // availability, duplicates and the last-move rule, then does the swap.
    }
}
