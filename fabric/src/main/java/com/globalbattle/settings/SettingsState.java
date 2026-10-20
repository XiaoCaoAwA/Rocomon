package com.globalbattle.settings;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SettingsState(boolean editable, boolean roco, boolean spawnRoco, boolean spawnPokemon, boolean remembered, String message) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<SettingsState> ID = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath("rocomon", "settings_state"));
   public static final StreamCodec<FriendlyByteBuf, SettingsState> CODEC = CustomPacketPayload.codec(SettingsState::write, SettingsState::read);

   private void write(FriendlyByteBuf var1) {
      var1.writeBoolean(this.editable);
      var1.writeBoolean(this.roco);
      var1.writeBoolean(this.spawnRoco);
      var1.writeBoolean(this.spawnPokemon);
      var1.writeBoolean(this.remembered);
      var1.writeUtf(this.message, 512);
   }

   private static SettingsState read(FriendlyByteBuf var0) {
      return new SettingsState(var0.readBoolean(), var0.readBoolean(), var0.readBoolean(), var0.readBoolean(), var0.readBoolean(), var0.readUtf(512));
   }

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return ID;
   }
}
