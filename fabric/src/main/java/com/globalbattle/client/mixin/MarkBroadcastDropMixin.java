package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.client.net.battle.BattleMessageHandler;
import com.cobblemon.mod.common.net.messages.client.battle.BattleMessagePacket;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.marks.MarkCatalog;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({BattleMessageHandler.class})
public abstract class MarkBroadcastDropMixin {
   private static int dropped;
   private static int passed;

   @Inject(
      method = {"handle(Lcom/cobblemon/mod/common/net/messages/client/battle/BattleMessagePacket;Lnet/minecraft/client/MinecraftClient;)V"},
      at = @At("HEAD"),
      cancellable = true,
      require = 0
   )
   private void globalbattle$dropMarkBroadcast(BattleMessagePacket packet, Minecraft client, CallbackInfo ci) {
      List<Component> messages = packet.getMessages();
      if (messages != null && !messages.isEmpty()) {
         for(Component message : messages) {
            if (!MarkCatalog.isMarkBroadcast(message)) {
               if (message != null && passed++ < 2) {
                  GlobalBattleCoreMod.LOGGER.info("[Rocomon] 战斗播报闸在跑：这条放行（{} 条 Text，第一条={}）。", messages.size(), message.getString());
               }

               return;
            }
         }

         if (dropped++ < 3) {
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 印记增减的战斗播报已吞掉 {} 条（机器行照发，chip 行与层数不受影响）。", dropped);
         }

         ci.cancel();
      }
   }
}
