package com.globalbattle.settings;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SettingsRequest(boolean apply, boolean roco, boolean spawnRoco, boolean spawnPokemon, boolean remember) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<SettingsRequest> ID = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath("rocomon", "settings_request"));
   public static final StreamCodec<FriendlyByteBuf, SettingsRequest> CODEC = CustomPacketPayload.codec(SettingsRequest::write, SettingsRequest::read);

   private void write(FriendlyByteBuf var1) {
      var1.writeBoolean(this.apply);
      var1.writeBoolean(this.roco);
      var1.writeBoolean(this.spawnRoco);
      var1.writeBoolean(this.spawnPokemon);
      var1.writeBoolean(this.remember);
   }

   private static SettingsRequest read(FriendlyByteBuf var0) {
      return new SettingsRequest(var0.readBoolean(), var0.readBoolean(), var0.readBoolean(), var0.readBoolean(), var0.readBoolean());
   }

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return ID;
   }
}
