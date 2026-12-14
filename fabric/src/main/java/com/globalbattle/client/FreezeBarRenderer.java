package com.globalbattle.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class FreezeBarRenderer {
   public static final int BAR_W = 97;
   public static final int BAR_H = 4;
   public static final int BAR_Y = 22;
   public static final int OUR_X = 38;
   public static final int FOE_X = 5;
   public static final int COND_BAR_W = 97;
   public static final int COND_BAR_Y = 16;
   public static final int COND_OUR_X = 26;
   public static final int COND_FOE_X = 5;
   public static final int PER_LAYER = 5;
   public static final int CAP = 100;
   public static final int MAX_STACKS = 20;
   public static final int ICE = -8061185;
   public static final int ICE_MID = -9445401;
   public static final int ICE_HI = -1507329;
   public static final int ICE_DARK = -13665131;
   public static final int GLYPH = -197380;
   static final int VEIL_ALPHA = 88;

   private FreezeBarRenderer() {
   }

   // A positive snapshot stores 1 + the threshold in quarter-percent units.
   // Fall back to the original bar when connected to a server without this field.
   public static float ratio(int stacks, int snapshot, boolean immune) {
      if (stacks <= 0) return 0;
      if (snapshot > 0) return Math.min(CAP, (snapshot - 1) / 4.0F);
      return immune ? 0 : Math.min(CAP, PER_LAYER * stacks);
   }

   public static int draw(GuiGraphics ctx, int tileX, int tileY, boolean ourSide, boolean compact, float percent, float hpRatio) {
      if (percent <= 0) {
         return 0;
      } else {
         int k = pixelsPerGuiUnit();
         int x0 = ourSide ? (compact ? 26 : 38) : (compact ? 5 : 5);
         int w = compact ? 97 : 97;
         int y0 = compact ? 16 : 22;
         int grow = Math.round(w * percent / 100.0F);
         if (grow <= 0) {
            return 0;
         } else {
            int gx = ourSide ? x0 : x0 + w - grow;
            float shown = Math.max(0.0F, Math.min(1.0F, hpRatio));
            int blood = Math.round((float)w * shown);
            int rimCells = Math.min(grow, blood);
            int gapCells = grow - rimCells;
            int barTop = (tileY + y0) * k;
            int barH = 4 * k;
            ctx.pose().pushPose();
            ctx.pose().scale(1.0F / (float)k, 1.0F / (float)k, 1.0F / (float)k);
            if (rimCells > 0) {
               drawRim(ctx, (tileX + (ourSide ? x0 : x0 + w - rimCells)) * k, barTop, rimCells * k, barH, k);
            }

            if (gapCells > 0) {
               drawSlab(ctx, (tileX + (ourSide ? x0 + rimCells : x0 + w - grow)) * k, barTop, gapCells * k, barH, k);
            }

            int tip = ourSide ? gx + grow - 1 : gx;
            drawNeedle(ctx, (tileX + tip) * k, barTop, barH, ourSide, k);
            ctx.pose().popPose();
            return grow;
         }
      }
   }

   public static int pixelsPerGuiUnit() {
      Minecraft client = Minecraft.getInstance();
      if (client != null && client.getWindow() != null) {
         int k = (int)Math.round(client.getWindow().getGuiScale());
         return Math.max(1, k);
      } else {
         return 1;
      }
   }

   private static void drawRim(GuiGraphics ctx, int x, int y, int len, int h, int k) {
      ctx.fill(x, y, x + len, y + h, withAlpha(-9445401, 88));
      ctx.fill(x, y, x + len, y + 3 * k / 4 + 1, withAlpha(-1507329, 170));
      ctx.fill(x, y + h - 2, x + len, y + h, withAlpha(-13665131, 150));
      crystals(ctx, x, y, len, h);
      drawRime(ctx, x, y, len, k);
      drawIcicles(ctx, x, y + h, len, k);

      for(int i = 0; i + 6 < len; i += 22 * k / 4) {
         drawSnowflake(ctx, x + i + 5, y + h / 2 - 1, 2 * k / 4 + 1);
      }

   }

   private static void drawSlab(GuiGraphics ctx, int x, int y, int len, int h, int k) {
      ctx.fill(x, y, x + len, y + h, -9445401);
      ctx.fill(x, y, x + len, y + 3, -1507329);
      ctx.fill(x, y + h - 2, x + len, y + h, -13665131);
      crystals(ctx, x, y, len, h);
      drawRime(ctx, x, y, len, k);
      drawIcicles(ctx, x, y + h, len, k);
      drawSnowflake(ctx, x + len / 2, y + h / 2 - 1, 3 * k / 4);
   }

   private static void crystals(GuiGraphics ctx, int x, int y, int len, int h) {
      int top = y + 3;
      int bottom = y + h - 2;
      if (bottom > top) {
         for(int i = 0; i < len; i += 6) {
            ctx.fill(x + i, top, x + i + 1, bottom, withAlpha(-1507329, 120));
            if (i + 3 < len) {
               ctx.fill(x + i + 3, top, x + i + 4, bottom, withAlpha(-13665131, 90));
            }
         }

      }
   }

   private static void drawRime(GuiGraphics ctx, int x, int y, int len, int k) {
      for(int j = 0; j < 3; ++j) {
         ctx.fill(x, y - 1 - j, x + len, y - j, withAlpha(-8061185, 150 - j * 45));
      }

   }

   private static void drawIcicles(GuiGraphics ctx, int x, int yBottom, int len, int k) {
      for(int i = 0; i < len - 2; i += 17) {
         int drop = 5 - i / 17 % 3;
         ctx.fill(x + i, yBottom, x + i + 2, yBottom + drop, withAlpha(-9445401, 200));
         ctx.fill(x + i, yBottom, x + i + 1, yBottom + drop - 1, withAlpha(-8061185, 170));
         ctx.fill(x + i, yBottom + drop - 1, x + i + 2, yBottom + drop, withAlpha(-1507329, 235));
      }

   }

   private static void drawSnowflake(GuiGraphics ctx, int cx, int cy, int arm) {
      if (arm < 1) {
         arm = 1;
      }

      for(int d = -arm; d <= arm; ++d) {
         ctx.fill(cx + d, cy, cx + d + 1, cy + 1, withAlpha(-1507329, 190));
         ctx.fill(cx, cy + d, cx + 1, cy + d + 1, withAlpha(-1507329, 190));
      }

      for(int d = 1; d < arm; ++d) {
         for(int sx = -1; sx <= 1; sx += 2) {
            for(int sy = -1; sy <= 1; sy += 2) {
               ctx.fill(cx + sx * d, cy + sy * d, cx + sx * d + 1, cy + sy * d + 1, withAlpha(-8061185, 150));
            }
         }
      }

   }

   private static void drawNeedle(GuiGraphics ctx, int x, int y, int h, boolean ourSide, int k) {
      int left = ourSide ? x - 2 : x;

      for(int j = 0; j < h + 4; ++j) {
         int w = j % 4 < 2 ? 2 : 1;
         ctx.fill(ourSide ? left : x + (2 - w), y - 2 + j, (ourSide ? left : x + (2 - w)) + w, y - 1 + j, withAlpha(-197380, 245 - 12 * (j % 3)));
      }

      ctx.fill(left, y - 3, left + 2, y - 2, -1507329);
   }

   private static int withAlpha(int rgb, int alpha) {
      return Math.max(0, Math.min(255, alpha)) << 24 | rgb & 16777215;
   }
}
