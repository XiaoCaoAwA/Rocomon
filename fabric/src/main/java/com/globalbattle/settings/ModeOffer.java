package com.globalbattle.settings;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ModeOffer(UUID token, boolean roco) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<ModeOffer> ID = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath("rocomon", "mode_offer"));
   public static final StreamCodec<FriendlyByteBuf, ModeOffer> CODEC = CustomPacketPayload.codec(ModeOffer::write, ModeOffer::read);

   private void write(FriendlyByteBuf var1) {
      var1.writeUUID(this.token);
      var1.writeBoolean(this.roco);
   }

   private static ModeOffer read(FriendlyByteBuf var0) {
      return new ModeOffer(var0.readUUID(), var0.readBoolean());
   }

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return ID;
   }
}
