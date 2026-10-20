package com.globalbattle.net;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record BattleEnergyS2CPayload(List<SlotEnergy> slots) implements CustomPacketPayload {
   public static final ResourceLocation PAYLOAD_ID = ResourceLocation.fromNamespaceAndPath("rocomon", "energy");
   public static final CustomPacketPayload.Type<BattleEnergyS2CPayload> ID;
   private static final int MAX_SLOTS = 8;
   private static final int MAX_COSTS = 12;
   public static final StreamCodec<FriendlyByteBuf, BattleEnergyS2CPayload> CODEC;

   private void write(FriendlyByteBuf buf) {
      buf.writeVarInt(this.slots.size());

      for(SlotEnergy s : this.slots) {
         buf.writeUtf(s.slot());
         buf.writeVarInt(s.energy());
         buf.writeVarInt(s.max());
         buf.writeVarInt(s.pending());
         int n = Math.min(s.moveIds().size(), s.costs().size());
         buf.writeVarInt(n);

         for(int i = 0; i < n; ++i) {
            buf.writeUtf((String)s.moveIds().get(i));
            buf.writeVarInt((Integer)s.costs().get(i));
         }
      }

   }

   private static BattleEnergyS2CPayload read(FriendlyByteBuf buf) {
      int count = clamp(buf.readVarInt(), 0, 8);
      List<SlotEnergy> out = new ArrayList(Math.max(1, count));

      for(int i = 0; i < count; ++i) {
         String slot = buf.readUtf();
         int energy = buf.readVarInt();
         int max = buf.readVarInt();
         int pending = buf.readVarInt();
         int n = clamp(buf.readVarInt(), 0, 12);
         List<String> ids = new ArrayList(Math.max(1, n));
         List<Integer> costs = new ArrayList(Math.max(1, n));

         for(int j = 0; j < n; ++j) {
            ids.add(buf.readUtf());
            costs.add(buf.readVarInt());
         }

         out.add(new SlotEnergy(slot, energy, max, pending, ids, costs));
      }

      return new BattleEnergyS2CPayload(out);
   }

   private static int clamp(int v, int lo, int hi) {
      return v < lo ? lo : Math.min(v, hi);
   }

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return ID;
   }

   static {
      ID = new CustomPacketPayload.Type(PAYLOAD_ID);
      CODEC = CustomPacketPayload.codec(BattleEnergyS2CPayload::write, BattleEnergyS2CPayload::read);
   }

   public static record SlotEnergy(String slot, int energy, int max, int pending, List<String> moveIds, List<Integer> costs) {
   }
}
