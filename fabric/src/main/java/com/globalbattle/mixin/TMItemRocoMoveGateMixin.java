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
      method = {"processInteraction(Lnet/minecraft/class_3222;Lcom/cobblemon/mod/common/entity/pokemon/PokemonEntity;Lnet/minecraft/class_1799;)Z"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false, require = 0
   )
   private void rocomon$blockRocoMoveFromTm(ServerPlayer player, PokemonEntity entity, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
      if(com.globalbattle.rules.SystemSwitches.rocoBattleSystem()){
         player.displayClientMessage(Component.literal("洛克模式不能使用招式机").withStyle(ChatFormatting.RED),false);
         cir.setReturnValue(false);
         return;
      }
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
