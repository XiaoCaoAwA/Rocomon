package com.globalbattle.net;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record BattleFengxianS2CPayload(List<RocoLedger> sides) implements CustomPacketPayload {
   public static final ResourceLocation PAYLOAD_ID = ResourceLocation.fromNamespaceAndPath("rocomon", "fengxian");
   public static final CustomPacketPayload.Type<BattleFengxianS2CPayload> ID;
   private static final int MAX_SIDES = 4;
   public static final StreamCodec<FriendlyByteBuf, BattleFengxianS2CPayload> CODEC;

   private void write(FriendlyByteBuf buf) {
      buf.writeVarInt(this.sides.size());

      for(RocoLedger l : this.sides) {
         buf.writeUtf(l.side());
         buf.writeVarInt(l.points());
         buf.writeVarInt(l.max());
      }

   }

   private static BattleFengxianS2CPayload read(FriendlyByteBuf buf) {
      int count = Math.max(0, Math.min(buf.readVarInt(), 4));
      List<RocoLedger> out = new ArrayList(Math.max(1, count));

      for(int i = 0; i < count; ++i) {
         String side = buf.readUtf();
         int points = Math.max(0, buf.readVarInt());
         int max = Math.max(0, buf.readVarInt());
         out.add(new RocoLedger(side, points, max));
      }

      return new BattleFengxianS2CPayload(out);
   }

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return ID;
   }

   static {
      ID = new CustomPacketPayload.Type(PAYLOAD_ID);
      CODEC = CustomPacketPayload.codec(BattleFengxianS2CPayload::write, BattleFengxianS2CPayload::read);
   }

   public static record RocoLedger(String side, int points, int max) {
   }
}
