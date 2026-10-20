package com.globalbattle.client.config;

import com.globalbattle.rules.SystemSwitches;
import com.globalbattle.settings.SettingsRequest;
import com.globalbattle.settings.SettingsState;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class SystemsConfigScreen extends Screen {
   private final Screen parent;
   private boolean roco;
   private boolean spawnRoco;
   private boolean spawnPokemon;
   private boolean editable;
   private boolean requested;
   private boolean waiting;
   private boolean ready;
   private boolean ask = true;
   private String status = "";

   public SystemsConfigScreen(Screen var1) {
      super(Component.literal("Rocomon 系统设置"));
      this.parent = var1;
      this.roco = SystemSwitches.rocoBattleSystem();
      this.spawnRoco = SystemSwitches.spawnsRoco();
      this.spawnPokemon = SystemSwitches.spawnsVanilla();
   }

   protected void init() {
      if (!this.requested) {
         this.requested = true;
         if (this.minecraft != null && this.minecraft.getConnection() != null) {
            if (ClientPlayNetworking.canSend(SettingsRequest.ID)) {
               this.waiting = true;
               this.status = "正在读取服务端设置……";
               ClientPlayNetworking.send(new SettingsRequest(false, false, false, false, false));
            } else {
               this.editable = false;
               this.status = "服务端未提供设置接口，请由服务器管理员修改。";
            }
         } else {
            this.ready = true;
            this.editable = true;
            this.status = "当前修改本机设置。";
         }
      }

      int var1 = this.width / 2 - 155;
      this.addToggle(var1, 48, 0);
      this.addToggle(var1, 74, 1);
      this.addToggle(var1, 100, 2);
      this.addToggle(var1, 126, 3);
      Button var2 = Button.builder(Component.literal("应用设置"), (var1x) -> this.apply()).bounds(var1, 160, 150, 20).build();
      var2.active = this.ready && !this.waiting;
      this.addRenderableWidget(var2);
      this.addRenderableWidget(Button.builder(Component.literal("返回"), (var1x) -> this.onClose()).bounds(var1 + 160, 160, 150, 20).build());
   }

   private String caption(int var1) {
      String var10000;
      switch (var1) {
         case 0 -> var10000 = "个人默认模式：" + (this.roco ? "洛克（仅洛克精灵）" : "宝可梦");
         case 1 -> var10000 = "洛克精灵自然刷新：" + (this.spawnRoco ? "开启" : "关闭");
         case 2 -> var10000 = "宝可梦自然刷新：" + (this.spawnPokemon ? "开启" : "关闭");
         default -> var10000 = "普通对战前询问模式：" + (this.ask ? "是" : "否（记住选择）");
      }

      return var10000;
   }

   private void addToggle(int var1, int var2, int var3) {
      Button var4 = Button.builder(Component.literal(this.caption(var3)), (var2x) -> {
         if (var3 == 0) {
            this.roco = !this.roco;
         } else if (var3 == 1) {
            this.spawnRoco = !this.spawnRoco;
         } else if (var3 == 2) {
            this.spawnPokemon = !this.spawnPokemon;
         } else {
            this.ask = !this.ask;
         }

         var2x.setMessage(Component.literal(this.caption(var3)));
      }).bounds(var1, var2, 310, 20).build();
      var4.active = this.ready && !this.waiting && (var3 == 0 || var3 == 3 || this.editable);
      this.addRenderableWidget(var4);
   }

   private void apply() {
      if (this.ready && !this.waiting) {
         if (this.minecraft != null && this.minecraft.getConnection() != null) {
            if (!ClientPlayNetworking.canSend(SettingsRequest.ID)) {
               return;
            }

            this.waiting = true;
            this.status = "正在应用设置……";
            ClientPlayNetworking.send(new SettingsRequest(true, this.roco, this.spawnRoco, this.spawnPokemon, !this.ask));
         } else {
            SystemSwitches.save(this.roco, this.spawnRoco, this.spawnPokemon);
            this.status = "本机设置已保存。";
         }

         this.rebuildWidgets();
      }
   }

   public void receive(SettingsState var1) {
      this.ready = true;
      this.editable = var1.editable();
      this.roco = var1.roco();
      this.spawnRoco = var1.spawnRoco();
      this.spawnPokemon = var1.spawnPokemon();
      this.ask = !var1.remembered();
      this.waiting = false;
      this.status = var1.message();
      this.rebuildWidgets();
   }

   public void onClose() {
      if (this.minecraft != null) {
         this.minecraft.setScreen(this.parent);
      }

   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
      var1.drawCenteredString(this.font, this.title, this.width / 2, 24, 16777215);
      var1.drawCenteredString(this.font, Component.literal(this.status), this.width / 2, 194, 12303291);
      var1.drawCenteredString(this.font, Component.literal("F8 打开设置；可在选项 → 控制 → 按键绑定中修改"), this.width / 2, 210, 12303291);
   }
}
