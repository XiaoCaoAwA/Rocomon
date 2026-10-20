package com.globalbattle.client;

import com.cobblemon.mod.common.battles.InBattleMove;
import com.cobblemon.mod.common.client.gui.battle.subscreen.BattleMoveSelection;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;

public final class ChargeButton {
   public static final int SIZE = 22;
   private static final int FIELD = -15592938;
   private static final int FRAME = -8478496;
   private static final int FRAME_FULL = -11250596;
   private static final int HOVER = -3342;
   private static final int CREAM = -3342;

   private ChargeButton() {
   }

   public static Rect anchor(List<? extends BattleMoveSelection.MoveTile> tiles) {
      BattleMoveSelection.MoveTile charge = chargeTile(tiles);
      if (charge == null) {
         return null;
      } else {
         float maxX = Float.MIN_VALUE;
         float minY = Float.MAX_VALUE;
         float maxY = Float.MIN_VALUE;
         int seen = 0;

         for(BattleMoveSelection.MoveTile t : tiles) {
            if (t != charge) {
               ++seen;
               maxX = Math.max(maxX, t.getX() + 92.0F);
               minY = Math.min(minY, t.getY());
               maxY = Math.max(maxY, t.getY() + 24.0F);
            }
         }

         if (seen == 0) {
            return null;
         } else {
            int cx = (int)(maxX + 13.0F + 11.0F);
            int cy = (int)((minY + maxY) / 2.0F);
            return new Rect(cx - 11, cy - 11);
         }
      }
   }

   public static BattleMoveSelection.MoveTile chargeTile(List<? extends BattleMoveSelection.MoveTile> tiles) {
      if (tiles == null) {
         return null;
      } else {
         for(BattleMoveSelection.MoveTile t : tiles) {
            if (isCharge(t.getMove())) {
               return t;
            }
         }

         return null;
      }
   }

   public static boolean isCharge(InBattleMove move) {
      return move != null && (hits(move.getId()) || hits(move.getMove()));
   }

   private static boolean hits(String s) {
      return s != null && s.toLowerCase(Locale.ROOT).contains("jueneng");
   }

   public static boolean usable() {
      EnergyClientState.Snap e = EnergyClientState.ours();
      return e.energy() < e.max();
   }

   public static void draw(GuiGraphics ctx, Rect r, boolean hovered) {
      int cx = r.cx();
      int cy = r.cy();
      int rad = 11;
      disc(ctx, cx, cy, rad, usable() ? (hovered ? -3342 : -8478496) : -11250596);
      disc(ctx, cx, cy, rad - 1, -15592938);

      for(int k = 0; k < 2; ++k) {
         int w = rad - 6;
         int baseY = cy + rad - 7 - k * 5;

         for(int i = 0; i <= w; ++i) {
            ctx.fill(cx - w + i, baseY - i, cx - w + i + 1, baseY - i + 1, -3342);
            ctx.fill(cx + i, baseY - w + i, cx + i + 1, baseY - w + i + 1, -3342);
         }
      }

   }

   private static void disc(GuiGraphics ctx, int cx, int cy, int rad, int color) {
      for(int dy = -rad; dy <= rad; ++dy) {
         int hw = (int)Math.floor(Math.sqrt((double)(rad * rad) - (double)dy * (double)dy));
         ctx.fill(cx - hw, cy + dy, cx + hw + 1, cy + dy + 1, color);
      }

   }

   public static record Rect(int x, int y) {
      public int cx() {
         return this.x + 11;
      }

      public int cy() {
         return this.y + 11;
      }

      public boolean has(int mx, int my) {
         int dx = mx - this.cx();
         int dy = my - this.cy();
         int r = 11;
         return dx * dx + dy * dy <= r * r;
      }
   }
}
