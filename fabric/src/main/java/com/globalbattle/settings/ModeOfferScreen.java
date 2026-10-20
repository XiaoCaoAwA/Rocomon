package com.globalbattle.settings;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ModeOfferScreen extends Screen {
   private final ModeOffer offer;
   private boolean remember = true;
   private boolean answered;

   public ModeOfferScreen(ModeOffer var1) {
      super(Component.literal("选择本场对战模式"));
      this.offer = var1;
   }

   protected void init() {
      int var1 = this.width / 2 - 150;
      this.addRenderableWidget(Button.builder(Component.literal("宝可梦模式"), (var1x) -> this.answer(true, false)).bounds(var1, 70, 145, 20).build());
      this.addRenderableWidget(Button.builder(Component.literal("洛克模式"), (var1x) -> this.answer(true, true)).bounds(var1 + 155, 70, 145, 20).build());
      this.addRenderableWidget(Button.builder(Component.literal("记住选择：" + (this.remember ? "是" : "否")), (var1x) -> {
         this.remember = !this.remember;
         var1x.setMessage(Component.literal("记住选择：" + (this.remember ? "是" : "否")));
      }).bounds(var1, 104, 300, 20).build());
      this.addRenderableWidget(Button.builder(Component.literal("取消对战"), (var1x) -> this.onClose()).bounds(var1, 136, 300, 20).build());
   }

   private void answer(boolean var1, boolean var2) {
      if (!this.answered) {
         this.answered = true;
         ClientPlayNetworking.send(new ModeAnswer(this.offer.token(), var1, var2, this.remember));
         if (this.minecraft != null) {
            this.minecraft.setScreen((Screen)null);
         }

      }
   }

   public void onClose() {
      this.answer(false, this.offer.roco());
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
      var1.drawCenteredString(this.font, this.title, this.width / 2, 34, 16777215);
      var1.drawCenteredString(this.font, Component.literal("洛克模式仅允许洛克精灵参战"), this.width / 2, 170, 12303291);
      var1.drawCenteredString(this.font, Component.literal("记住后不再逐场提示，可按 F8 修改"), this.width / 2, 186, 12303291);
   }
}
