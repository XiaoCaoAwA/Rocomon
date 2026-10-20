package com.globalbattle.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class EnergyUiRenderer {
   private static final ResourceLocation STRIP = ResourceLocation.fromNamespaceAndPath("cobblemon", "textures/gui/battle/energy_badge_strip.png");
   private static final ResourceLocation PENDING = ResourceLocation.fromNamespaceAndPath("cobblemon", "textures/gui/battle/energy_badge_pending.png");
   private static final ResourceLocation CHIP = ResourceLocation.fromNamespaceAndPath("cobblemon", "textures/gui/battle/status_chip_jueneng.png");
   private static final ResourceLocation PIP = ResourceLocation.fromNamespaceAndPath("cobblemon", "textures/gui/battle/energy_pip.png");
   private static final ResourceLocation PIP_RED = ResourceLocation.fromNamespaceAndPath("cobblemon", "textures/gui/battle/energy_pip_red.png");
   public static final int BADGE = 22;
   public static final int FRAMES = 11;

   private EnergyUiRenderer() {
   }

   public static void drawBadge(GuiGraphics ctx, int x, int y, int energy, int max, int pending, boolean alignRight) {
      try {
         int e = Math.max(0, Math.min(10, energy));
         int u = 0;
         int v = e * 22;
         if (alignRight) {
            ctx.blit(STRIP, x, y, (float)u, (float)v, 22, 22, 22, 242);
         } else {
            ctx.blit(STRIP, x, y, (float)u, (float)v, 22, 22, 22, 242);
         }

         if (pending > 0) {
            ctx.blit(PENDING, x, y, 0.0F, 0.0F, 22, 22, 22, 22);
         }

         Font tr = Minecraft.getInstance().font;
         String label = energy + "/" + max;
         int tx = alignRight ? x - tr.width(label) - 3 : x + 22 + 3;
         ctx.drawString(tr, label, tx, y + 7, -3342, true);
      } catch (Throwable var13) {
      }

   }

   public static void drawPip(GuiGraphics ctx, int x, int y, boolean affordable) {
      try {
         ResourceLocation id = affordable ? PIP : PIP_RED;
         ctx.blit(id, x, y, 0.0F, 0.0F, 2, 2, 2, 2);
      } catch (Throwable var5) {
      }

   }

   public static void drawChargeChip(GuiGraphics ctx, int x, int y) {
      try {
         ctx.blit(CHIP, x, y, 0.0F, 0.0F, 16, 16, 16, 16);
         Font tr = Minecraft.getInstance().font;
         ctx.drawString(tr, "+5", x + 18, y + 4, -3342, false);
      } catch (Throwable var4) {
      }

   }
}
