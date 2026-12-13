package com.globalbattle.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SystemSyncS2CPayload(boolean rocoBattle, String modeEffects) implements CustomPacketPayload {
   public static final ResourceLocation PAYLOAD_ID = ResourceLocation.fromNamespaceAndPath("rocomon", "system_v3");
   public static final CustomPacketPayload.Type<SystemSyncS2CPayload> ID;
   public static final StreamCodec<FriendlyByteBuf, SystemSyncS2CPayload> CODEC;

   private void write(FriendlyByteBuf buf) {
      buf.writeBoolean(this.rocoBattle);
      buf.writeByteArray(ModeSyncCompression.encode(this.modeEffects));
   }

   private static SystemSyncS2CPayload read(FriendlyByteBuf buf) {
      return new SystemSyncS2CPayload(buf.readBoolean(), ModeSyncCompression.decode(buf.readByteArray(ModeSyncCompression.MAX_PACKED)));
   }

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return ID;
   }

   static {
      ID = new CustomPacketPayload.Type(PAYLOAD_ID);
      CODEC = CustomPacketPayload.codec(SystemSyncS2CPayload::write, SystemSyncS2CPayload::read);
   }
}
