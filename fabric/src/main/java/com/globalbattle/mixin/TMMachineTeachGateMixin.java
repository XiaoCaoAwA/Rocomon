package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.net.messages.server.block.TMMachineTeachMovePacket;
import com.cobblemon.mod.common.net.serverhandling.block.TMMachineTeachMoveHandler;
import com.globalbattle.rules.RocoMoveGate;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({TMMachineTeachMoveHandler.class})
public abstract class TMMachineTeachGateMixin {
   @Inject(
      method = {"handle(Lcom/cobblemon/mod/common/net/messages/server/block/TMMachineTeachMovePacket;Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/class_3222;)V"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false, require = 0
   )
   private void rocomon$blockRocoMoveFromTmMachine(TMMachineTeachMovePacket packet, MinecraftServer server, ServerPlayer player, CallbackInfo ci) {
      if(com.globalbattle.rules.SystemSwitches.rocoBattleSystem()){
         player.displayClientMessage(Component.literal("洛克模式不能使用招式机").withStyle(ChatFormatting.RED),false);
         ci.cancel();
         return;
      }
      MoveTemplate tmMove;
      try {
         tmMove = packet.getMoveTemplate();
      } catch (Throwable var7) {
         return;
      }

      if (RocoMoveGate.blocked(tmMove)) {
         RocoMoveGate.noteBlocked("技能机方块", tmMove.getName());
         player.displayClientMessage(Component.literal("关掉「洛克王国对战系统」时不能学这条招：").withStyle(ChatFormatting.RED).append(tmMove.getDisplayName()), false);
         ci.cancel();
      }
   }
}
