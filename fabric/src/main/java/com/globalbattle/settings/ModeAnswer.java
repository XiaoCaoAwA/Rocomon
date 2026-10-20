package com.globalbattle.settings;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ModeAnswer(UUID token, boolean accept, boolean roco, boolean remember) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<ModeAnswer> ID = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath("rocomon", "mode_answer"));
   public static final StreamCodec<FriendlyByteBuf, ModeAnswer> CODEC = CustomPacketPayload.codec(ModeAnswer::write, ModeAnswer::read);

   private void write(FriendlyByteBuf var1) {
      var1.writeUUID(this.token);
      var1.writeBoolean(this.accept);
      var1.writeBoolean(this.roco);
      var1.writeBoolean(this.remember);
   }

   private static ModeAnswer read(FriendlyByteBuf var0) {
      return new ModeAnswer(var0.readUUID(), var0.readBoolean(), var0.readBoolean(), var0.readBoolean());
   }

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return ID;
   }
}
