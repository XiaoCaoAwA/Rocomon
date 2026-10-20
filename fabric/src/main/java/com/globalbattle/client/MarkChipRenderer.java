package com.globalbattle.client;

import com.cobblemon.mod.common.api.pokemon.stats.Stat;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.marks.MarkCatalog;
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
   private static final int[] SIGN_PLUS = new int[]{0, 2, 7, 2, 0};
   private static final int[] SIGN_MINUS = new int[]{0, 0, 7, 0, 0};
   private static final String ART_NAMESPACE = "cobblemon";
   private static final String ART_DIR = "textures/battle/status/";
   private static final Map<String, Integer> STATUS_BAR = Map.of("psn", -1941408, "tox", -1941408, "brn", -1941408, "frz", -1941408, "par", -1941408, "slp", -1941408);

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
      if (count != 0) {
         int step = 18;
         int x = rightAligned ? anchorX - (count * 16 + (count - 1) * 2) : anchorX;
         int y = rowY;
         if (statusArt != null) {
            drawArtChip(ctx, x, rowY, statusArt, (Integer)STATUS_BAR.get(statusArt));
            note(out, x, rowY, MarkHover.Kind.STATUS, statusArt, 0);
            x += step;
         }

         if (marks != null) {
            for(BattleMarksClientState.View mark : marks) {
               drawChip(ctx, x, y, mark);
               note(out, x, y, MarkHover.Kind.MARK, mark.id(), mark.stacks());
               x += step;
            }
         }

         if (hasField) {
            drawArtChip(ctx, x, y, fieldId, BAR[MarkCatalog.Polarity.NEUTRAL.ordinal()]);
            note(out, x, y, MarkHover.Kind.FIELD, fieldId, 0);
         }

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
                  drawArtChip(ctx, x, rowY, "stat_" + id, v > 0 ? BAR[0] : BAR[1]);
                  drawBadge(ctx, x, rowY, (v > 0 ? "+" : "-") + Math.abs(v));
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
      drawFrame(ctx, x, y, MarkCatalog.art(mark.id(), "cobblemon", "textures/battle/status/"), BAR[clampPolarity(mark.polarity())]);
      drawStack(ctx, x, y, Math.max(0, mark.stacks()));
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
      if (stacks >= 1) {
         drawBadge(ctx, x, y, stacks > 99 ? "99" : Integer.toString(stacks));
      }
   }

   private static void drawBadge(GuiGraphics ctx, int x, int y, String text) {
      int glyphs = text.length();
      boolean[][] lit = new boolean[5][glyphs * 4 - 1];

      for(int g = 0; g < glyphs; ++g) {
         char ch = text.charAt(g);
         int[] mask = digitMask(ch);
         if (mask != null) {
            for(int row = 0; row < 5; ++row) {
               for(int col = 0; col < 3; ++col) {
                  lit[row][g * 4 + col] = (mask[row] & 1 << 2 - col) != 0;
               }
            }
         }
      }

      int ox = x + 16 - 5 - (glyphs - 1) * 4;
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

   private static int[] digitMask(char ch) {
      if (ch >= '0' && ch <= '9') {
         return DIGITS[ch - 48];
      } else if (ch == '+') {
         return SIGN_PLUS;
      } else {
         return ch == '-' ? SIGN_MINUS : null;
      }
   }

   private static void note(List<MarkHover.Chip> out, int x, int y, MarkHover.Kind kind, String id, int value) {
      if (out != null) {
         out.add(new MarkHover.Chip(x, y, 16, 18, kind, id, value));
      }

   }

   private static int clampPolarity(MarkCatalog.Polarity polarity) {
      int i = polarity == null ? 2 : polarity.ordinal();
      return i >= 0 && i < BAR.length ? i : 2;
   }
}
