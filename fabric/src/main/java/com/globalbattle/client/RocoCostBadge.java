package com.globalbattle.client;

import java.util.Arrays;
import net.minecraft.client.gui.GuiGraphics;

public final class RocoCostBadge {
   public static final int STONE_X = 81;
   public static final int STONE_Y = 16;
   public static final int STONE_R = 6;
   static final int STAR_X = 68;
   static final int STAR_Y = 16;
   static final int DARK = -13684945;
   static final int WHITE = -197380;
   private static final int BLUE = -8478496;
   private static final int GOLD = -1328619;
   private static final int RED = -1289642;
   static final String[] STAR = new String[]{"...#...", "...#...", "..###..", "#######", "..###..", "...#...", "...#..."};
   static final String[][] DIGIT = new String[][]{{"###", "#.#", "#.#", "#.#", "###"}, {".#.", "##.", ".#.", ".#.", "###"}, {"###", "..#", "###", "#..", "###"}, {"###", "..#", "###", "..#", "###"}, {"#.#", "#.#", "###", "..#", "..#"}, {"###", "#..", "###", "..#", "###"}, {"###", "#..", "###", "#.#", "###"}, {"###", "..#", "..#", ".#.", ".#."}, {"###", "#.#", "###", "#.#", "###"}, {"###", "#.#", "###", "..#", "###"}};

   private RocoCostBadge() {
   }

   public static int colorFor(int cost) {
      if (cost <= 2) {
         return -8478496;
      } else {
         return cost <= 5 ? -1328619 : -1289642;
      }
   }

   public static void draw(GuiGraphics ctx, int tileX, int tileY, int cost) {
      int col = colorFor(cost);
      double[][] body = hexagon((double)81.0F, (double)16.0F, (double)6.0F);
      poly(ctx, tileX, tileY, hexagon((double)81.0F, (double)16.0F, (double)7.0F), -13684945);
      poly(ctx, tileX, tileY, body, col);
      int hx = (int)Math.round((double)6.0F * Math.cos((Math.PI / 6D)));
      line(ctx, tileX, tileY, 81 - hx, 13, 81, 10, shade(col, 1.55));
      line(ctx, tileX, tileY, 81, 22, 81 + hx, 19, shade(col, 0.6));
      // Temporary surcharges and Fearless Heart can exceed the base 0-8 range.
      String price = Integer.toString(Math.max(0, cost));
      int width = 4 * price.length() - 1;
      int left = Math.min(STONE_X - width / 2, STONE_X + STONE_R - width);
      int star = Math.min(STAR_X, left - 6);
      sprite(ctx, tileX, tileY, STAR, star - STAR.length / 2, STAR_Y - STAR.length / 2, WHITE, true);
      for (int i = 0; i < price.length(); i++) {
         String[] digit = DIGIT[price.charAt(i) - '0'];
         sprite(ctx, tileX, tileY, digit, left + i * 4, STONE_Y - digit.length / 2, WHITE, true);
      }

   }

   public static void drawStar(GuiGraphics ctx, int cx, int cy) {
      sprite(ctx, cx - STAR.length / 2, cy - STAR.length / 2, STAR, 0, 0, -197380, true);
   }

   private static double[][] hexagon(double cx, double cy, double r) {
      double[][] p = new double[6][2];

      for(int k = 0; k < 6; ++k) {
         double a = (Math.PI / 3D) * (double)k - (Math.PI / 2D);
         p[k][0] = cx + r * Math.cos(a);
         p[k][1] = cy + r * Math.sin(a);
      }

      return p;
   }

   private static void poly(GuiGraphics ctx, int ox, int oy, double[][] pts, int color) {
      double minY = Double.MAX_VALUE;
      double maxY = -Double.MAX_VALUE;

      for(double[] p : pts) {
         minY = Math.min(minY, p[1]);
         maxY = Math.max(maxY, p[1]);
      }

      int n = pts.length;
      double[] xs = new double[n];

      for(int y = (int)Math.floor(minY); y <= (int)Math.ceil(maxY); ++y) {
         double yc = (double)y + (double)0.5F;
         int k = 0;

         for(int i = 0; i < n; ++i) {
            double[] a = pts[i];
            double[] b = pts[(i + 1) % n];
            if (a[1] <= yc && yc < b[1] || b[1] <= yc && yc < a[1]) {
               xs[k++] = a[0] + (yc - a[1]) * (b[0] - a[0]) / (b[1] - a[1]);
            }
         }

         if (k >= 2) {
            Arrays.sort(xs, 0, k);

            for(int i = 0; i + 1 < k; i += 2) {
               int x0 = (int)Math.round(xs[i]);
               int x1 = (int)Math.round(xs[i + 1]) - 1;
               if (x1 >= x0) {
                  ctx.fill(ox + x0, oy + y, ox + x1 + 1, oy + y + 1, color);
               }
            }
         }
      }

   }

   private static void line(GuiGraphics ctx, int ox, int oy, int x0, int y0, int x1, int y1, int color) {
      int dx = Math.abs(x1 - x0);
      int dy = -Math.abs(y1 - y0);
      int sx = x0 < x1 ? 1 : -1;
      int sy = y0 < y1 ? 1 : -1;
      int err = dx + dy;

      while(true) {
         ctx.fill(ox + x0, oy + y0, ox + x0 + 1, oy + y0 + 1, color);
         if (x0 == x1 && y0 == y1) {
            return;
         }

         int e2 = 2 * err;
         if (e2 >= dy) {
            err += dy;
            x0 += sx;
         }

         if (e2 <= dx) {
            err += dx;
            y0 += sy;
         }
      }
   }

   private static void sprite(GuiGraphics ctx, int ox, int oy, String[] mask, int x0, int y0, int color, boolean outline) {
      if (outline) {
         for(int dy = -1; dy <= 1; ++dy) {
            for(int dx = -1; dx <= 1; ++dx) {
               if (dx == 0 || dy == 0) {
                  blit(ctx, ox, oy, mask, x0 + dx, y0 + dy, -13684945);
               }
            }
         }
      }

      blit(ctx, ox, oy, mask, x0, y0, color);
   }

   private static void blit(GuiGraphics ctx, int ox, int oy, String[] mask, int x0, int y0, int color) {
      for(int ry = 0; ry < mask.length; ++ry) {
         String row = mask[ry];

         for(int rx = 0; rx < row.length(); ++rx) {
            if (row.charAt(rx) == '#') {
               ctx.fill(ox + x0 + rx, oy + y0 + ry, ox + x0 + rx + 1, oy + y0 + ry + 1, color);
            }
         }
      }

   }

   private static int shade(int argb, double k) {
      int a = argb >>> 24;
      int r = Math.min(255, (int)((double)(argb >> 16 & 255) * k));
      int g = Math.min(255, (int)((double)(argb >> 8 & 255) * k));
      int b = Math.min(255, (int)((double)(argb & 255) * k));
      return a << 24 | r << 16 | g << 8 | b;
   }
}
