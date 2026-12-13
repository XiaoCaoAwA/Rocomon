package com.globalbattle.net;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record BattleStageS2CPayload(List<SlotStage> slots) implements CustomPacketPayload {
   public static final ResourceLocation PAYLOAD_ID = ResourceLocation.fromNamespaceAndPath("rocomon", "stage");
   public static final CustomPacketPayload.Type<BattleStageS2CPayload> ID;
   private static final int MAX_SLOTS = 24;
   private static final int MAX_STATS = 5;
   public static final StreamCodec<FriendlyByteBuf, BattleStageS2CPayload> CODEC;

   private void write(FriendlyByteBuf buf) {
      buf.writeVarInt(this.slots.size());

      for(SlotStage s : this.slots) {
         buf.writeUtf(s.slot());
         int n = Math.min(s.statIds().size(), s.stages().size());
         buf.writeVarInt(n);

         for(int i = 0; i < n; ++i) {
            buf.writeUtf((String)s.statIds().get(i));
            buf.writeVarInt((Integer)s.stages().get(i));
         }
      }

   }

   private static BattleStageS2CPayload read(FriendlyByteBuf buf) {
      int count = clamp(buf.readVarInt(), 0, 24);
      List<SlotStage> out = new ArrayList(Math.max(1, count));

      for(int i = 0; i < count; ++i) {
         String slot = buf.readUtf();
         int n = clamp(buf.readVarInt(), 0, 5);
         List<String> ids = new ArrayList(Math.max(1, n));
         List<Integer> stages = new ArrayList(Math.max(1, n));

         for(int j = 0; j < n; ++j) {
            ids.add(buf.readUtf());
            stages.add(buf.readVarInt());
         }

         out.add(new SlotStage(slot, ids, stages));
      }

      return new BattleStageS2CPayload(out);
   }

   private static int clamp(int v, int lo, int hi) {
      return v < lo ? lo : Math.min(v, hi);
   }

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return ID;
   }

   static {
      ID = new CustomPacketPayload.Type(PAYLOAD_ID);
      CODEC = CustomPacketPayload.codec(BattleStageS2CPayload::write, BattleStageS2CPayload::read);
   }

   public static record SlotStage(String slot, List<String> statIds, List<Integer> stages) {
   }
}
