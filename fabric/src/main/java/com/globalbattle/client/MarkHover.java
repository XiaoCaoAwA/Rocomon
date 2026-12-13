package com.globalbattle.client;

import com.cobblemon.mod.common.client.CobblemonResources;
import com.globalbattle.GlobalBattleCoreMod;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class MarkHover {
   private static final int DARK = -13684945;
   private static final int MID = -10000537;
   private static final int LIGHT = -7500403;
   private static final int HIGH = -3750202;
   private static final int GLYPH = -197380;
   private static final int PAD_X = 8;
   private static final int TEXT_TOP = 21;
   private static final int LINE_H = 10;
   private static final int FRAME = 6;
   private static final int ACTION_ROW_TOP = 85;
   private static Chip hovered;
   private static int logged;
   private static final List<Chip> CHIPS = new ArrayList();
   private static final Set<String> LOGGED = Collections.synchronizedSet(new HashSet());

   private MarkHover() {
   }

   public static List<Chip> chips() {
      return CHIPS;
   }

   public static void beginFrame() {
      CHIPS.clear();
   }

   public static String hoveredId() {
      Chip c = hovered;
      return c == null ? null : String.valueOf(c.kind()) + ":" + c.id();
   }

   public static void pick(List<Chip> chips, int mx, int my) {
      Chip hit = null;

      for(Chip c : chips) {
         if (c.has(mx, my)) {
            hit = c;
            break;
         }
      }

      hovered = hit;
   }

   public static void pick(int mx, int my) {
      pick(CHIPS, mx, my);
   }

   public static void render(GuiGraphics ctx, int mx, int my) {
      Chip c = hovered;
      if (c != null) {
         drawHighlight(ctx, c);
         Font tr = Minecraft.getInstance().font;
         Minecraft mc = Minecraft.getInstance();
         MutableComponent head = title(c);
         head.withStyle((s) -> s.withFont(CobblemonResources.INSTANCE.getDEFAULT_LARGE()));
         List<Component> body = wrap(tr, body(c), 170);
         int w = tr.width(head);

         for(Component line : body) {
            w = Math.max(w, tr.width(line));
         }

         int panelW = w + 16;
         int panelH = 21 + body.size() * 10 + 6;
         int screenW = mc.getWindow().getGuiScaledWidth();
         int screenH = mc.getWindow().getGuiScaledHeight();
         int gap = 9;
         int margin = 2;
         int top = c.y();
         int bottom = c.y() + c.h();
         int rowLeft = c.x();
         int rowRight = c.x() + c.w();

         for(Chip o : CHIPS) {
            if (o != c) {
               if (o.y() == c.y()) {
                  rowLeft = Math.min(rowLeft, o.x());
                  rowRight = Math.max(rowRight, o.x() + o.w());
               }

               if (o.x() + o.w() > c.x() && o.x() < c.x() + c.w()) {
                  top = Math.min(top, o.y());
                  bottom = Math.max(bottom, o.y() + o.h());
               }
            }
         }

         int limit = panelBottomLimit(screenH);
         int py;
         int px;
         if (bottom + 9 + panelH <= limit) {
            py = bottom + 9;
            px = c.x() + (c.w() - panelW) / 2;
         } else {
            py = Math.max(2, Math.min(top, limit - panelH));
            px = rowRight + 9;
            if (px + panelW > screenW - 2) {
               px = rowLeft - 9 - panelW;
            }

            if (px < 2) {
               px = c.x() + (c.w() - panelW) / 2;
               py = Math.max(2, limit - panelH);
            }
         }

         if (px < 2) {
            px = 2;
         }

         if (px + panelW > screenW - 2) {
            px = Math.max(2, screenW - panelW - 2);
         }

         drawPanel(ctx, tr, px, py, panelW, panelH, head, body);
         String var10000 = String.valueOf(c.kind());
         String key = var10000 + ":" + c.id() + ":" + c.x() + "," + c.y();
         if (logged < 12 && LOGGED.add(key)) {
            ++logged;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 印记悬停 {} {} 鼠标=({},{}) chip=({},{},{},{}) 面板=({},{}) {}x{} 行={} 底界={}", new Object[]{c.kind(), c.id(), mx, my, c.x(), c.y(), c.w(), c.h(), px, py, panelW, panelH, body.size(), limit});
         }

      }
   }

   private static int panelBottomLimit(int screenH) {
      return screenH - 85 - 3;
   }

   private static void drawHighlight(GuiGraphics ctx, Chip c) {
      ring(ctx, c.x() - 2, c.y() - 2, c.x() + c.w() + 2, c.y() + c.h() + 2, -13684945);
      ring(ctx, c.x() - 1, c.y() - 1, c.x() + c.w() + 1, c.y() + c.h() + 1, -197380);
   }

   private static void ring(GuiGraphics ctx, int x1, int y1, int x2, int y2, int color) {
      ctx.fill(x1, y1, x2, y1 + 1, color);
      ctx.fill(x1, y2 - 1, x2, y2, color);
      ctx.fill(x1, y1 + 1, x1 + 1, y2 - 1, color);
      ctx.fill(x2 - 1, y1 + 1, x2, y2 - 1, color);
   }

   private static List<Component> wrap(Font tr, MutableComponent text, int maxWidth) {
      String s = text.getString();
      List<Component> lines = new ArrayList();

      int end;
      for(int start = 0; start < s.length(); start = end) {
         for(end = start; end + 1 <= s.length() && tr.width(s.substring(start, end + 1)) <= maxWidth; ++end) {
         }

         if (end == start) {
            end = start + 1;
         }

         lines.add(Component.literal(s.substring(start, end)));
      }

      return lines;
   }

   private static void drawPanel(GuiGraphics ctx, Font tr, int x, int y, int w, int h, Component title, List<Component> body) {
      plate(ctx, x, y, w, h);
      ctx.drawString(tr, title, x + 8, y + 7, -197380, false);
      int yy = y + 21;

      for(Component line : body) {
         ctx.drawString(tr, line, x + 8, yy, -3750202, false);
         yy += 10;
      }

   }

   private static void plate(GuiGraphics ctx, int x, int y, int w, int h) {
      ctx.fill(x, y, x + w, y + h, -13684945);
      ctx.fill(x + 2, y + 5, x + w - 2, y + h - 2, -10000537);
      ctx.fill(x + 5, y + 6, x + w - 5, y + h - 3, -13684945);
      ctx.fill(x + 1, y + 1, x + 2, y + h - 2, -7500403);
      ctx.fill(x + w - 2, y + 1, x + w - 1, y + h - 2, -7500403);
      ctx.fill(x + 2, y + h - 2, x + w - 2, y + h - 1, -7500403);
      ctx.fill(x + 2, y + 1, x + w - 2, y + 2, -3750202);
      ctx.fill(x + 2, y + 2, x + w - 2, y + 5, -7500403);
      ctx.fill(x + 1, y + 2, x + 2, y + 5, -3750202);
      ctx.fill(x + w - 2, y + 2, x + w - 1, y + 5, -3750202);
   }

   private static MutableComponent title(Chip c) {
      MutableComponent var10000;
      switch (c.kind().ordinal()) {
         case 0 -> var10000 = Component.translatable("rocomon.mark." + c.id() + ".name");
         case 1 -> var10000 = Component.translatable("cobblemon.ui.status." + c.id());
         case 2 -> var10000 = Component.translatable("rocomon.stat." + c.id() + ".name");
         case 3 -> var10000 = Component.translatable("rocomon.field." + c.id() + ".name");
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   private static MutableComponent body(Chip c) {
      switch (c.kind().ordinal()) {
         case 0:
            if (c.id().equals("fangqingbuff")) return Component.literal("光系技能威力 +" + (c.value() * 10) + "%（" + c.value() + "层，每层10%）。永久增益，换人保留，本场战斗结束清除。");
            MutableComponent t = Component.translatable("rocomon.mark." + c.id() + ".desc");
            if (c.value() > 1) {
               return t.append(Component.translatable("rocomon.mark.stacks", new Object[]{c.value()}));
            }

            return t;
         case 1:
            return Component.translatable("rocomon.status." + c.id() + ".desc");
         case 2:
            int stage = Math.max(-99, Math.min(99, c.value()));
            return Component.translatable("rocomon.stat.desc", new Object[]{(stage > 0 ? "+" : "-") + Math.abs(stage), rocoMultiplier(stage)});
         case 3:
            return Component.translatable("rocomon.field." + c.id() + ".desc");
         default:
            return Component.empty();
      }
   }

   static String rocoMultiplier(int stage) {
      int k = Math.max(1, Math.min(109, 10 + stage));
      return k / 10 + "." + k % 10;
   }

   public static enum Kind {
      MARK,
      STATUS,
      STAT,
      FIELD;
   }

   public static record Chip(int x, int y, int w, int h, Kind kind, String id, int value) {
      boolean has(int mx, int my) {
         return mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + this.h;
      }
   }
}
