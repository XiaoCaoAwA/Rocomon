package com.globalbattle.client;

import com.cobblemon.mod.common.api.pokemon.stats.Stat;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.marks.MarkCatalog;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

public final class MarkChipRenderer {
   public static final int CHIP = 16;
   public static final int GAP = 2;
   public static final int BELOW_TILE_GAP = 2;
   private static final int ART = 16;
   private static final int ART_PX_DEFAULT = 48;
   private static final Map<ResourceLocation, Integer> ART_PX = new HashMap();
   private static final Set<String> MISS_LOGGED = new HashSet();
   private static final int MAX_MISS_LOGGED = 8;
   private static int missLogged;
   public static final int ROW_H = 18;
   private static final int STACK_FG = -1;
   private static final int STACK_OUTLINE = -14542310;
   private static final int BAR_NEGATIVE = -1941408;
   private static final int[] BAR = new int[]{-11087762, -1941408, -8478496};
   public static final int STAT_CAP = 99;
   private static final List<String> STAT_ORDER = List.of("atk", "def", "spa", "spd", "spe");
   private static final int[][] DIGITS = new int[][]{{7, 5, 5, 5, 7}, {2, 6, 2, 2, 7}, {7, 1, 7, 4, 7}, {7, 1, 7, 1, 7}, {5, 5, 7, 1, 1}, {7, 4, 7, 1, 7}, {7, 4, 7, 5, 7}, {7, 1, 2, 2, 2}, {7, 5, 7, 5, 7}, {7, 5, 7, 1, 7}};
   private static final String ART_NAMESPACE = "cobblemon";
   private static final String ART_DIR = "textures/battle/status/";
   private static final Map<String, Integer> STATUS_BAR = Map.of("psn", -1941408, "tox", -1941408, "brn", -1941408, "frz", -1941408, "par", -1941408, "slp", -1941408);

   // A cost reduction has a minus sign but is beneficial.
   record Effect(String label, String title, String description, boolean minus, boolean beneficial) {}

   private static final Map<String, Effect> EFFECTS = Map.ofEntries(
      Map.entry("optcostdown", new Effect("耗", "耗能降低", "每层技能能耗 -1 点。", true, true)),
      Map.entry("optpowerup", new Effect("威", "威力增加", "每层攻击威力 +10 点。", false, true)),
      Map.entry("optpowerdown", new Effect("威", "威力降低", "每层攻击威力 -10 点。", true, false)),
      Map.entry("optdrainup", new Effect("吸", "吸血增加", "每层吸血 +10%。", false, true)),
      Map.entry("optcomboup", new Effect("连", "连击增加", "每层连击 +1 次。", false, true)),
      Map.entry("optcombodown", new Effect("连", "连击降低", "每层连击 -1 次。", true, false)),
      Map.entry("optspeedup", new Effect("速", "速度增加", "每层速度 +10 点。", false, true)),
      Map.entry("optspeeddown", new Effect("速", "速度降低", "每层速度 -10 点。", true, false)),
      Map.entry("rocorooted", new Effect("禁", "禁足", "无法离场，剩余 %s 回合。", false, false)),
      Map.entry("duckstun", new Effect("晕", "眩晕", "无法出招，可换人。", false, false)),
      Map.entry("guozao", new Effect("耗", "聒噪", "每层攻击技能能耗 +1 点。", false, false)),
      Map.entry("reshenbase", new Effect("热", "热身（普通）", "下次攻击威力变为 2 倍。", false, true)),
      Map.entry("reshen", new Effect("热", "热身（应对成功）", "下次攻击威力变为 4 倍。", false, true)),
      Map.entry("toxicattack", new Effect("毒", "附加中毒", "每层使攻击附加 1 层中毒。", false, true)),
      Map.entry("permatkup", new Effect("物", "永久物攻提升", "每层物攻 +10%。", false, true)),
      Map.entry("permatkdown", new Effect("物", "永久物攻降低", "每层物攻 -10%。", true, false)),
      Map.entry("permspaup", new Effect("魔", "永久魔攻提升", "每层魔攻 +10%。", false, true)),
      Map.entry("permspadown", new Effect("魔", "永久魔攻降低", "每层魔攻 -10%。", true, false)),
      Map.entry("permdefup", new Effect("防", "永久物防提升", "每层物防 +10%。", false, true)),
      Map.entry("permdefdown", new Effect("防", "永久物防降低", "每层物防 -10%。", true, false)),
      Map.entry("permspdup", new Effect("抗", "永久魔防提升", "每层魔防 +10%。", false, true)),
      Map.entry("permspddown", new Effect("抗", "永久魔防降低", "每层魔防 -10%。", true, false)),
      Map.entry("permspeup", new Effect("速", "永久速度提升", "每层速度 +10 点。", false, true)),
      Map.entry("permspedown", new Effect("速", "永久速度降低", "每层速度 -10 点。", true, false)),
      Map.entry("optpriorityup", new Effect("先", "先手提高", "每层先手 +1。", false, true)),
      Map.entry("permpowerup", new Effect("威", "永久威力提高", "每层攻击威力 +10 点。", false, true)),
      Map.entry("permpowerdown", new Effect("威", "永久威力降低", "每层攻击威力 -10 点。", true, false)),
      Map.entry("permcostup", new Effect("耗", "永久能耗提高", "每层技能能耗 +1 点。", false, false)),
      Map.entry("permcostdown", new Effect("耗", "永久能耗降低", "每层技能能耗 -1 点。", true, true)),
      Map.entry("permcomboup", new Effect("连", "永久连击提高", "每层连击 +1 次。", false, true)),
      Map.entry("permcombodown", new Effect("连", "永久连击降低", "每层连击 -1 次。", true, false)),
      Map.entry("permpriorityup", new Effect("先", "永久先手提高", "每层先手 +1。", false, true)),
      Map.entry("permprioritydown", new Effect("先", "永久先手降低", "每层先手 -1。", true, false)),
      Map.entry("permdrainup", new Effect("吸", "永久吸血提高", "每层吸血 +10%。", false, true)),
      Map.entry("optprioritydown", new Effect("先", "先手降低", "每层先手 -1。", true, false)),
      Map.entry("rocoseed", new Effect("寄", "寄生", "回合末每层吸取目标最大生命的 2%。", false, false)),
      Map.entry("overload", new Effect("载", "过载", "每层额外施放一次技能，照常耗能。", false, true)),
      Map.entry("jinu", new Effect("耗", "激怒", "每层使其他技能能耗 +1 点。", false, false)),
      Map.entry("caokong", new Effect("耗", "操控", "每层使所选技能能耗 +1 点。", false, false)),
      Map.entry("chixugaowen", new Effect("威", "持续高温", "下次攻击威力翻倍。", false, true)),
      Map.entry("snowtax", new Effect("耗", "瞬间零度", "每层使受影响技能能耗 +1 点。", false, false)),
      Map.entry("attacktax", new Effect("耗", "攻击技能能耗增加", "每层攻击技能能耗 +1 点。", false, false)),
      Map.entry("optcostup", new Effect("耗", "全技能能耗增加", "每层技能能耗 +1 点。", false, false)),
      Map.entry("optnextpower", new Effect("威", "伺机而动", "每层使下次攻击威力 +10 点。", false, true)),
      Map.entry("optnextcost", new Effect("耗", "蓄水", "每层使下次技能能耗 -1 点。", true, true))
   );

   static Effect effect(String id) {
      return id == null ? null : EFFECTS.get(id);
   }

   /** Temporary and permanent effects share art, but keep separate values and tooltips. */
   static String effectArt(String id) {
      return switch (id) {
         case "permatkup", "permatkdown" -> "stat_atk";
         case "permspaup", "permspadown" -> "stat_spa";
         case "permdefup", "permdefdown" -> "stat_def";
         case "permspdup", "permspddown" -> "stat_spd";
         case "optspeedup", "optspeeddown", "permspeup", "permspedown" -> "stat_spe";
         case "optnextpower", "chixugaowen", "permpowerup" -> "optpowerup";
         case "permpowerdown" -> "optpowerdown";
         case "optnextcost", "permcostdown" -> "optcostdown";
         case "permcostup", "guozao" -> "optcostup";
         case "permcomboup" -> "optcomboup";
         case "permcombodown" -> "optcombodown";
         case "permpriorityup" -> "optpriorityup";
         case "permprioritydown" -> "optprioritydown";
         case "permdrainup" -> "optdrainup";
         case "reshenbase" -> "reshen";
         case "duckstun" -> "stun";
         case "toxicattack" -> "poisonmark";
         default -> id;
      };
   }

   // The icon and hover text share one unsigned count. Leave the raw value for the battle log.
   static int badgeLayers(String id, int raw) {
      int value = Math.abs(raw);
      int layers = switch (id) {
         case "permatkup", "permatkdown", "permspaup", "permspadown",
              "permdefup", "permdefdown", "permspdup", "permspddown",
              "permspeup", "permspedown", "permpowerup", "permpowerdown",
              "permdrainup", "optdrainup", "optpowerup", "optpowerdown",
              "optnextpower", "optspeedup", "optspeeddown" -> value / 10;
         // These carry a duration, multiplier or presence flag, not a stack count.
         case "rocorooted", "duckstun", "reshenbase", "reshen", "chixugaowen", "keqiu" -> 0;
         default -> value;
      };
      return Math.min(STAT_CAP, layers);
   }

   public static String canonicalStatId(Stat stat) {
      if (stat == Stats.ATTACK) {
         return "atk";
      } else if (stat == Stats.DEFENCE) {
         return "def";
      } else if (stat == Stats.SPECIAL_ATTACK) {
         return "spa";
      } else if (stat == Stats.SPECIAL_DEFENCE) {
         return "spd";
      } else {
         return stat == Stats.SPEED ? "spe" : null;
      }
   }

   public static String canonicalStatId(String showdownKey) {
      if (showdownKey == null) {
         return null;
      } else {
         String k = showdownKey.toLowerCase(Locale.ROOT);
         return STAT_ORDER.contains(k) ? k : null;
      }
   }

   private MarkChipRenderer() {
   }

   public static void drawRow(GuiGraphics ctx, int anchorX, int rowY, List<BattleMarksClientState.View> marks, String statusShowdownName, String fieldId, boolean rightAligned, List<MarkHover.Chip> out) {
      String statusArt = statusShowdownName != null && STATUS_BAR.containsKey(statusShowdownName) ? statusShowdownName : null;
      if (statusArt != null && !artPresent(artOf(statusArt))) {
         statusArt = null;
      }

      boolean hasField = fieldId != null && !fieldId.isEmpty() && artPresent(artOf(fieldId));
      int count = (marks == null ? 0 : marks.size()) + (statusArt == null ? 0 : 1) + (hasField ? 1 : 0);
      if (count == 0) return;
      int width = count * (CHIP + GAP) - GAP;
      int x = rightAligned ? anchorX - width : anchorX;
      String field = hasField ? fieldId : null;
      // Refraction can add several effects to an already full status row.
      // Do not spill into the opposing team or wrap onto the stat row.
      if (marks != null && !marks.isEmpty()) {
         int middle = Minecraft.getInstance().getWindow().getGuiScaledWidth() / 2;
         int available = (rightAligned ? anchorX - middle : middle - anchorX) - GAP;
         if (available > 0 && available < width) {
            float scale = (float)available / width;
            int left = rightAligned ? anchorX - available : anchorX;
            int start = out == null ? 0 : out.size();
            ctx.pose().pushPose();
            try {
               ctx.pose().translate(left, rowY, 0);
               ctx.pose().scale(scale, scale, 1);
               drawCells(ctx, 0, 0, marks, statusArt, field, out);
            } finally {
               ctx.pose().popPose();
            }
            if (out != null) {
               for (int i = start; i < out.size(); i++) {
                  MarkHover.Chip cell = out.get(i);
                  int offset = Math.round(cell.x() * scale);
                  int end = Math.round((cell.x() + cell.w()) * scale);
                  out.set(i, new MarkHover.Chip(left + offset, rowY, end - offset, Math.round(cell.h() * scale),
                        cell.kind(), cell.id(), cell.value()));
               }
            }
            return;
         }
      }
      drawCells(ctx, x, rowY, marks, statusArt, field, out);
   }

   private static void drawCells(GuiGraphics ctx, int x, int y, List<BattleMarksClientState.View> marks,
                                 String statusArt, String field, List<MarkHover.Chip> out) {
      if (statusArt != null) {
         drawArtChip(ctx, x, y, statusArt, STATUS_BAR.get(statusArt));
         note(out, x, y, MarkHover.Kind.STATUS, statusArt, 0);
         x += CHIP + GAP;
      }
      if (marks != null) {
         for (BattleMarksClientState.View mark : marks) {
            drawChip(ctx, x, y, mark);
            note(out, x, y, MarkHover.Kind.MARK, mark.id(), mark.stacks());
            x += CHIP + GAP;
         }
      }
      if (field != null) {
         drawArtChip(ctx, x, y, field, BAR[MarkCatalog.Polarity.NEUTRAL.ordinal()]);
         note(out, x, y, MarkHover.Kind.FIELD, field, 0);
      }
   }

   public static int drawStatRow(GuiGraphics ctx, int anchorX, int rowY, Map<String, Integer> stagesByName, boolean rightAligned, List<MarkHover.Chip> out) {
      if (stagesByName != null && !stagesByName.isEmpty()) {
         int step = 18;
         int drawn = 0;

         for(String id : STAT_ORDER) {
            Integer stage = (Integer)stagesByName.get(id);
            if (stage != null && stage != 0) {
               ++drawn;
            }
         }

         if (drawn == 0) {
            return 0;
         } else {
            int x = rightAligned ? anchorX - (drawn * 16 + (drawn - 1) * 2) : anchorX;
            int drawnSoFar = 0;

            for(String id : STAT_ORDER) {
               Integer stage = (Integer)stagesByName.get(id);
               if (stage != null && stage != 0) {
                  int v = Math.max(-99, Math.min(99, stage));
                  drawStatArt(ctx, x, rowY, id, v < 0);
                  drawStack(ctx, x, rowY, Math.abs(v));
                  note(out, x, rowY, MarkHover.Kind.STAT, id, v);
                  x += step;
                  ++drawnSoFar;
               }
            }

            return drawnSoFar;
         }
      } else {
         return 0;
      }
   }

   private static ResourceLocation artOf(String artId) {
      return ResourceLocation.fromNamespaceAndPath("cobblemon", "textures/battle/status/" + artId + ".png");
   }

   private static void drawArtChip(GuiGraphics ctx, int x, int y, String artId, int barColor) {
      drawFrame(ctx, x, y, artOf(artId), barColor);
   }

   private static void drawChip(GuiGraphics ctx, int x, int y, BattleMarksClientState.View mark) {
      Effect effect = effect(mark.id());
      if (effect != null) {
         int bar = BAR[effect.beneficial() ? 0 : 1];
         String icon = effectArt(mark.id());
         if (icon.startsWith("stat_")) {
            drawStatArt(ctx, x, y, icon.substring(5), effect.minus());
         } else {
            ResourceLocation art = artOf(icon);
            if (artPx(art) > 0) {
               drawFrame(ctx, x, y, art, bar);
            } else if (BUILTIN.containsKey(icon)) {
               drawBuiltin(ctx, x, y, BUILTIN.get(icon), effect.beneficial());
            } else {
               drawTextChip(ctx, x, y, effect.label(), bar);
            }
         }
         if (mark.id().startsWith("perm")) drawPermanentDot(ctx, x, y);
         drawStack(ctx, x, y, badgeLayers(mark.id(), mark.stacks()));
         return;
      }
      drawFrame(ctx, x, y, MarkCatalog.art(mark.id(), "cobblemon", "textures/battle/status/"), BAR[clampPolarity(mark.polarity())]);
      if ("fangqingbuff".equals(mark.id())) drawPermanentDot(ctx, x, y);
      drawStack(ctx, x, y, badgeLayers(mark.id(), mark.stacks()));
   }

   private static void drawPermanentDot(GuiGraphics ctx, int x, int y) {
      ctx.fill(x + 1, y, x + 3, y + 4, STACK_FG);
      ctx.fill(x, y + 1, x + 4, y + 3, STACK_FG);
   }

   private static void drawStatArt(GuiGraphics ctx, int x, int y, String stat, boolean down) {
      String base = "stat_" + stat;
      if (!down) {
         drawArtChip(ctx, x, y, base, BAR[0]);
         return;
      }
      ResourceLocation negative = artOf(base + "_down");
      if (artPx(negative) > 0) {
         drawFrame(ctx, x, y, negative, BAR_NEGATIVE);
         return;
      }
      ResourceLocation original = artOf(base);
      int px = artPx(original);
      if (px <= 0) return;
      // getShaderColor returns a live array. Save components before tinting.
      float[] color = RenderSystem.getShaderColor();
      float r = color[0], g = color[1], b = color[2], a = color[3];
      try {
         ctx.setColor(1.9F * r, .16F * g, .18F * b, a);
         ctx.blit(original, x, y, CHIP, CHIP, 0.0F, 0.0F, px, px, px, px);
      } finally {
         ctx.setColor(r, g, b, a);
      }
      ctx.fill(x + 2, y + CHIP, x + CHIP - 2, y + ROW_H, BAR_NEGATIVE);
   }

   // Keep the energy symbol and use a red up-arrow until a resource pack supplies optcostup.
   private static final int[] COST_INCREASE = {
      0x0000, 0x0020, 0x0070, 0x00f8, 0x01fc, 0x0c70, 0x0c70, 0x1e70,
      0x7f80, 0x3f00, 0x1e00, 0x1e00, 0x3300, 0x0000, 0x0000, 0x0000
   };

   private static final Map<String,int[]> BUILTIN = Map.of(
         "optcostup", COST_INCREASE, "attacktax", COST_INCREASE, "snowtax", COST_INCREASE, "jinu", COST_INCREASE, "caokong", COST_INCREASE,
         "rocoseed", new int[]{0,0,0,0x003c,0x3c7c,0x3efc,0x3f78,0x1fb0,0x0fc0,0x0380,0x0380,0x0740,0x0c20,0,0,0},
         "overload", new int[]{0,0,0x03c0,0x0780,0x0780,0x0f00,0x1ff0,0x1fe0,0x03c0,0x0380,0x0700,0x0600,0x0400,0,0,0}
   );

   private static void drawBuiltin(GuiGraphics ctx, int x, int y, int[] shape, boolean positive) {
      int edge = positive ? 0xff137964 : 0xffb94337;
      int face = positive ? 0xff35c79b : 0xffea604e;
      ctx.fill(x + 4, y, x + 12, y + 16, edge);
      ctx.fill(x + 2, y + 2, x + 14, y + 14, edge);
      ctx.fill(x, y + 4, x + 16, y + 12, edge);
      ctx.fill(x + 4, y + 1, x + 12, y + 15, face);
      ctx.fill(x + 2, y + 3, x + 14, y + 13, face);
      ctx.fill(x + 1, y + 5, x + 15, y + 11, face);
      for (int row = 0; row < CHIP; row++) {
         int bits = shape[row];
         while (bits != 0) {
            int end = CHIP - Integer.numberOfTrailingZeros(bits);
            int start = end - 1;
            while (start > 0 && (bits & (0x10000 >> start)) != 0) --start;
            ctx.fill(x + start, y + row, x + end, y + row + 1, 0xfffff5da);
            bits &= 0xffff << (CHIP - start);
         }
      }
      ctx.fill(x + 2, y + CHIP, x + CHIP - 2, y + ROW_H, positive ? BAR[0] : BAR_NEGATIVE);
   }

   private static void drawTextChip(GuiGraphics ctx, int x, int y, String label, int bar) {
      var font = Minecraft.getInstance().font;
      ctx.fill(x, y, x + CHIP, y + CHIP, 0xFF242A35);
      ctx.drawString(font, label, x + (CHIP - font.width(label)) / 2, y + 1, STACK_FG, false);
      ctx.fill(x + 2, y + CHIP, x + CHIP - 2, y + ROW_H, bar);
   }

   private static void drawFrame(GuiGraphics ctx, int x, int y, ResourceLocation art, int barColor) {
      if (art != null) {
         int px = artPx(art);
         if (px > 0) {
            ctx.blit(art, x, y, 16, 16, 0.0F, 0.0F, px, px, px, px);
            ctx.fill(x + 2, y + 16, x + 16 - 2, y + 16 + 2, barColor);
         }
      }
   }

   private static int artPx(ResourceLocation art) {
      Integer hit = (Integer)ART_PX.get(art);
      if (hit != null) {
         return hit;
      } else {
         int px = 0;

         try {
            ResourceLocation probe = art.getPath().endsWith(".png") ? art : art.withSuffix(".png");
            Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(probe);
            if (res.isPresent()) {
               px = 48;
               InputStream in = ((Resource)res.get()).open();

               byte[] head;
               try {
                  head = in.readNBytes(24);
               } catch (Throwable var10) {
                  if (in != null) {
                     try {
                        in.close();
                     } catch (Throwable var9) {
                        var10.addSuppressed(var9);
                     }
                  }

                  throw var10;
               }

               if (in != null) {
                  in.close();
               }

               if (head.length >= 24 && head[1] == 80 && head[2] == 78 && head[3] == 71) {
                  px = (head[16] & 255) << 24 | (head[17] & 255) << 16 | (head[18] & 255) << 8 | head[19] & 255;
               }
            }
         } catch (Exception var11) {
            px = 48;
         }

         ART_PX.put(art, px);
         return px;
      }
   }

   private static boolean artPresent(ResourceLocation art) {
      if (art != null && artPx(art) > 0) {
         return true;
      } else {
         if (missLogged < 8 && MISS_LOGGED.add(String.valueOf(art))) {
            ++missLogged;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 角标缺图，这一格不画 id={}", art);
         }

         return false;
      }
   }

   private static void drawStack(GuiGraphics ctx, int x, int y, int stacks) {
      if (stacks < 1) return;
      String text = Integer.toString(Math.min(stacks, STAT_CAP));
      int glyphs = text.length();
      boolean[][] lit = new boolean[5][glyphs * 4 - 1];

      for(int g = 0; g < glyphs; ++g) {
         int[] mask = DIGITS[text.charAt(g) - '0'];
         for (int row = 0; row < 5; ++row) {
            for (int col = 0; col < 3; ++col) {
               lit[row][g * 4 + col] = (mask[row] & (1 << (2 - col))) != 0;
            }
         }
      }

      int ox = x + CHIP - glyphs * 4 - 1;
      int oy = y + 16 - 6;

      for(int pass = 0; pass < 2; ++pass) {
         for(int row = 0; row < 5; ++row) {
            for(int col = 0; col < lit[row].length; ++col) {
               if (lit[row][col]) {
                  if (pass != 0) {
                     ctx.fill(ox + col, oy + row, ox + col + 1, oy + row + 1, -1);
                  } else {
                     for(int dy = -1; dy <= 1; ++dy) {
                        for(int dx = -1; dx <= 1; ++dx) {
                           ctx.fill(ox + col + dx, oy + row + dy, ox + col + dx + 1, oy + row + dy + 1, -14542310);
                        }
                     }
                  }
               }
            }
         }
      }

   }

   private static void note(List<MarkHover.Chip> out, int x, int y, MarkHover.Kind kind, String id, int value) {
      if (out != null) {
         out.add(new MarkHover.Chip(x, y, CHIP, ROW_H, kind, id, value));
      }

   }

   private static int clampPolarity(MarkCatalog.Polarity polarity) {
      int i = polarity == null ? 2 : polarity.ordinal();
      return i >= 0 && i < BAR.length ? i : 2;
   }
}
