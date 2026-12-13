package com.globalbattle.net;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record BattleMarksS2CPayload(java.util.UUID battleId, List<SideMarks> sides) implements CustomPacketPayload {
   public static final ResourceLocation PAYLOAD_ID = ResourceLocation.fromNamespaceAndPath("globalbattle", "marks_v2");
   public static final CustomPacketPayload.Type<BattleMarksS2CPayload> ID;
   private static final int MAX_SIDES = 8;
   private static final int MAX_MARKS = 32;
   public static final StreamCodec<FriendlyByteBuf, BattleMarksS2CPayload> CODEC;

   private void write(FriendlyByteBuf buf) {
      buf.writeUUID(this.battleId);
      buf.writeVarInt(this.sides.size());

      for(SideMarks side : this.sides) {
         buf.writeUtf(side.sideId());
         buf.writeVarInt(side.marks().size());

         for(Mark m : side.marks()) {
            buf.writeUtf(m.id());
            buf.writeVarInt(m.stacks());
            buf.writeVarInt(m.polarity());
         }
      }

   }

   private static BattleMarksS2CPayload read(FriendlyByteBuf buf) {
      java.util.UUID battleId=buf.readUUID();
      int sideCount = clamp(buf.readVarInt(), 0, 8);
      List<SideMarks> sides = new ArrayList(Math.max(1, sideCount));

      for(int i = 0; i < sideCount; ++i) {
         String sideId = buf.readUtf();
         int markCount = clamp(buf.readVarInt(), 0, 32);
         List<Mark> marks = new ArrayList(Math.max(1, markCount));

         for(int j = 0; j < markCount; ++j) {
            marks.add(new Mark(buf.readUtf(), buf.readVarInt(), buf.readVarInt()));
         }

         sides.add(new SideMarks(sideId, marks));
      }

      return new BattleMarksS2CPayload(battleId, sides);
   }

   private static int clamp(int v, int lo, int hi) {
      return v < lo ? lo : Math.min(v, hi);
   }

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return ID;
   }

   static {
      ID = new CustomPacketPayload.Type(PAYLOAD_ID);
      CODEC = CustomPacketPayload.codec(BattleMarksS2CPayload::write, BattleMarksS2CPayload::read);
   }

   public static record Mark(String id, int stacks, int polarity) {
   }

   public static record SideMarks(String sideId, List<Mark> marks) {
   }
}
