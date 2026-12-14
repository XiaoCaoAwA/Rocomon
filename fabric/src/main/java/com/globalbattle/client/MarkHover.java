package com.globalbattle.client;

import com.cobblemon.mod.common.client.CobblemonResources;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.marks.MarkCatalog;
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
      hovered = null;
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
         int count = layers(c);
         if (count > 0) body.add(Component.translatable("rocomon.mark.stacks", count));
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
         boolean right = c.x() + c.w() / 2 >= screenW / 2;

         for(Chip o : CHIPS) {
            if (o != c) {
               if (o.y() == c.y() && right == (o.x() + o.w() / 2 >= screenW / 2)) {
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
         if (bottom + gap + panelH <= limit) {
            py = bottom + gap;
            px = c.x() + (c.w() - panelW) / 2;
         } else {
            py = Math.max(margin, Math.min(top, limit - panelH));
            px = right ? rowLeft - gap - panelW : rowRight + gap;
            if (px < margin || px + panelW > screenW - margin) {
               px = c.x() + (c.w() - panelW) / 2;
               // A full row can leave no side space on small windows.
               // Prefer the area above the chips to obscuring the hovered value.
               int above = top - gap - panelH;
               if (above < margin) above = c.y() - gap - panelH;
               py = Math.max(margin, Math.min(above, limit - panelH));
            }
         }

         int minX = BattleHudLayout.edge(true, margin, py, py + panelH, screenW);
         int maxX = BattleHudLayout.edge(false, screenW - margin, py, py + panelH, screenW) - panelW;
         if (maxX >= minX) px = Math.clamp(px, minX, maxX);
         else px = Math.max(margin, Math.min(px, screenW - margin - panelW));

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
      return screenH - ACTION_ROW_TOP - (com.globalbattle.rules.SystemSwitches.rocoBattleSystem() ? 26 : 0) - 3;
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
      if (c.kind() == Kind.MARK) {
         var effect = MarkChipRenderer.effect(c.id());
         if (effect != null) {
            boolean permanent = c.id().startsWith("perm");
            String group = effect.beneficial() ? "增益" : "减益";
            String name = permanent ? effect.title().replaceFirst("^永久", "") : effect.title();
            return Component.literal((permanent ? "永久" : "") + group + " · " + name);
         }
         var kind = MarkCatalog.kindOf(c.id());
         String label = c.id().equals("fangqingbuff") ? "永久增益" :
            kind == MarkCatalog.Kind.ABILITY ? "特性" : kind == MarkCatalog.Kind.DEBUFF ? "减益" :
            kind == MarkCatalog.Kind.BUFF ? "增益" : "印记";
         return Component.literal(label + " · ").append(Component.translatable("rocomon.mark." + c.id() + ".name"));
      }
      if (c.kind() == Kind.STATUS) return Component.translatable("cobblemon.ui.status." + c.id());
      if (c.kind() == Kind.FIELD) return Component.translatable("rocomon.field." + c.id() + ".name");
      return Component.literal(c.value() > 0 ? "增益 · " : "减益 · ").append(statName(c));
   }

   private static MutableComponent statName(Chip c) {
      return Component.translatable("rocomon.stat." + c.id() + ".name");
   }

   static int layers(Chip c) {
      return switch (c.kind()) {
         case MARK -> MarkChipRenderer.badgeLayers(c.id(), c.value());
         case STAT -> Math.min(MarkChipRenderer.STAT_CAP, Math.abs(c.value()));
         default -> 0;
      };
   }

   static MutableComponent body(Chip c) {
      return switch (c.kind()) {
         case MARK -> {
            var effect = MarkChipRenderer.effect(c.id());
            if (effect == null) yield Component.translatable("rocomon.mark." + c.id() + ".desc");
            // Only a remaining duration depends on the raw value.
            yield Component.literal(effect.description().replace("%s", Integer.toString(c.value())));
         }
         case STATUS -> Component.translatable("rocomon.status." + c.id() + ".desc");
         case STAT -> Component.translatable("rocomon.stat.desc", statName(c), c.value() > 0 ? "+" : "-");
         case FIELD -> Component.translatable("rocomon.field." + c.id() + ".desc");
      };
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
