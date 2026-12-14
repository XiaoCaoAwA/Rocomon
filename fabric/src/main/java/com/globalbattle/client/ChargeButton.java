package com.globalbattle.client;

import com.cobblemon.mod.common.battles.InBattleMove;
import com.cobblemon.mod.common.client.gui.battle.subscreen.BattleMoveSelection;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class ChargeButton {
   public static final int SIZE = 22;
   private static final ResourceLocation ICONS = ResourceLocation.fromNamespaceAndPath("rocomon", "textures/gui/charge.png");

   private ChargeButton() {
   }

   public static Rect anchor(List<? extends BattleMoveSelection.MoveTile> tiles) {
      BattleMoveSelection.MoveTile charge = chargeTile(tiles);
      if (charge == null) {
         return null;
      } else {
         // The first move also tracks panel animation. Leave the speed control at the left free.
         var first = tiles.getFirst();
         int x = (int)first.getX() + 12;
         int y = (int)first.getY() - SIZE - 5;
         return new Rect(x, y);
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
      return "jueneng".equalsIgnoreCase(s) || (s != null && s.toLowerCase(Locale.ROOT).endsWith(":jueneng"));
   }

   public static boolean usable() {
      return com.globalbattle.rules.SystemSwitches.rocoBattleSystem();
   }

   public static void draw(GuiGraphics ctx, Rect r, boolean hovered, boolean enabled) {
      // Three adjacent 22px frames: ready, hovered and unavailable.
      int frame = !enabled ? 2 : hovered ? 1 : 0;
      ctx.blit(ICONS, r.x(), r.y(), (float)(frame * SIZE), 0.0F, SIZE, SIZE, 3 * SIZE, SIZE);
   }

   static void disc(GuiGraphics ctx, int cx, int cy, int rad, int color) {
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

      // The charge tile has stepped corners. Keep the round hit test for Wish.
      public boolean hasCharge(int mx, int my) {
         int dx = mx - x;
         int dy = my - y;
         if (dx < 0 || dy < 0 || dx >= SIZE || dy >= SIZE) return false;
         int edge = Math.min(dy, SIZE - 1 - dy);
         int inset = edge == 0 ? 3 : edge < 3 ? 1 : 0;
         return dx >= inset && dx < SIZE - inset;
      }

      public boolean has(int mx, int my) {
         int dx = mx - this.cx();
         int dy = my - this.cy();
         int r = 11;
         return dx * dx + dy * dy <= r * r;
      }
   }
}
