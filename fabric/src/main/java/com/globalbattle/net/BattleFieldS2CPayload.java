package com.globalbattle.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record BattleFieldS2CPayload(String kind, String id) implements CustomPacketPayload {
   public static final ResourceLocation PAYLOAD_ID = ResourceLocation.fromNamespaceAndPath("rocomon", "field");
   public static final CustomPacketPayload.Type<BattleFieldS2CPayload> ID;
   public static final String NONE_KIND = "";
   public static final String WEATHER = "weather";
   public static final String TERRAIN = "terrain";
   public static final StreamCodec<FriendlyByteBuf, BattleFieldS2CPayload> CODEC;

   public static BattleFieldS2CPayload none() {
      return new BattleFieldS2CPayload("", "");
   }

   private void write(FriendlyByteBuf buf) {
      buf.writeUtf(this.kind == null ? "" : this.kind);
      buf.writeUtf(this.id == null ? "" : this.id);
   }

   private static BattleFieldS2CPayload read(FriendlyByteBuf buf) {
      String kind = buf.readUtf();
      String id = buf.readUtf();
      return !"weather".equals(kind) && !"terrain".equals(kind) ? none() : new BattleFieldS2CPayload(kind, id);
   }

   public boolean present() {
      return this.id != null && !this.id.isEmpty() && !"".equals(this.kind);
   }

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return ID;
   }

   static {
      ID = new CustomPacketPayload.Type(PAYLOAD_ID);
      CODEC = CustomPacketPayload.codec(BattleFieldS2CPayload::write, BattleFieldS2CPayload::read);
   }
}
