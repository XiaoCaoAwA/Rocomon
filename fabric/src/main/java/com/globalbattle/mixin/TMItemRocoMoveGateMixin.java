package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.item.components.TMMoveComponent;
import com.cobblemon.mod.common.item.interactive.TechnicalMachineItem;
import com.globalbattle.rules.RocoMoveGate;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({TechnicalMachineItem.class})
public abstract class TMItemRocoMoveGateMixin {
   @Inject(
      method = {"processInteraction(Lnet/minecraft/server/network/ServerPlayerEntity;Lcom/cobblemon/mod/common/entity/pokemon/PokemonEntity;Lnet/minecraft/item/ItemStack;)Z"},
      at = @At("HEAD"),
      cancellable = true,
      require = 0
   )
   private void rocomon$blockRocoMoveFromTm(ServerPlayer player, PokemonEntity entity, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
      MoveTemplate tmMove;
      try {
         tmMove = TMMoveComponent.Companion.getTMMove(stack);
      } catch (Throwable var7) {
         return;
      }

      if (RocoMoveGate.blocked(tmMove)) {
         RocoMoveGate.noteBlocked("技能机物品", tmMove.getName());
         player.displayClientMessage(Component.literal(RocoMoveGate.refusal()).withStyle(ChatFormatting.RED).append(tmMove.getDisplayName()), false);
         cir.setReturnValue(false);
      }
   }
}
