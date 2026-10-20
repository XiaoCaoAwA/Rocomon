package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.storage.PokemonStore;
import com.cobblemon.mod.common.api.storage.pc.link.PCLinkManager;
import com.cobblemon.mod.common.net.messages.server.BenchMovePacket;
import com.cobblemon.mod.common.net.serverhandling.storage.BenchMoveHandler;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.util.PlayerExtensionsKt;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.rules.RocoMoveGate;
import com.globalbattle.rules.SystemSwitches;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({BenchMoveHandler.class})
public abstract class BenchMoveHiddenSlotMixin {
   private static int rocomon$logged = 0;

   @Inject(
      method = {"handle(Lcom/cobblemon/mod/common/net/messages/server/BenchMovePacket;Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/server/network/ServerPlayerEntity;)V"},
      at = @At("HEAD"),
      cancellable = true,
      require = 0
   )
   private void rocomon$teachIntoHiddenSlot(BenchMovePacket packet, MinecraftServer server, ServerPlayer player, CallbackInfo ci) {
      if (packet.getOldMove() == null) {
         MoveTemplate neu = packet.getNewMove();
         if (neu != null && !SystemSwitches.rocoBattleSystem()) {
            PokemonStore<?> store = (PokemonStore<?>)(packet.isParty() ? PlayerExtensionsKt.party(player) : PCLinkManager.INSTANCE.getPC(player));
            if (store != null) {
               Pokemon pokemon = store.get(packet.getUuid());
               if (pokemon != null) {
                  if (pokemon.getAllAccessibleMoves().contains(neu)) {
                     if (RocoMoveGate.hiddenIn(pokemon) != null) {
                        pokemon.exchangeMove((MoveTemplate)null, neu);
                        if (rocomon$logged < 8) {
                           ++rocomon$logged;
                           GlobalBattleCoreMod.LOGGER.info("[Rocomon] 空位装招改走官方那条路 塞进={} 宠={} 途径={} 洛克玩法={}", new Object[]{neu.getName(), pokemon.getSpecies().getName(), packet.isParty() ? "队伍栏" : "电脑栏", SystemSwitches.rocoBattleSystem()});
                        }

                        ci.cancel();
                     }
                  }
               }
            }
         }
      }
   }
}
