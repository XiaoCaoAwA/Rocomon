package com.globalbattle.client;

import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.moves.categories.DamageCategories;
import com.globalbattle.data.RocoScripts;
import com.globalbattle.util.Ids;
import net.minecraft.resources.ResourceLocation;

public final class RocoClassBadge {
   public static final int PHYSICAL = 0;
   public static final int SPECIAL = 1;
   public static final int STATUS = 2;
   public static final int DEFEND = 3;
   public static final int ROW_H = 16;
   public static final int SHEET_H = 64;
   private static final ResourceLocation CATEGORIES_SHEET = ResourceLocation.fromNamespaceAndPath("rocomon", "textures/gui/roco_categories.png");
   private static String pendingId;
   private static MoveTemplate tooltipOwner;

   public static ResourceLocation categoriesSheet() {
      return CATEGORIES_SHEET;
   }

   public static int rowV(int kind) {
      return kind * 16;
   }

   private RocoClassBadge() {
   }

   public static void stashMove(Move move) {
      pendingId = move == null ? null : Ids.toId(move.getName());
   }

   public static void stashTemplate(MoveTemplate template) {
      pendingId = template == null ? null : Ids.toId(template.getName());
   }

   public static void stashTooltipOwner(MoveTemplate template) {
      tooltipOwner = template;
   }

   public static MoveTemplate tooltipOwner() {
      return tooltipOwner;
   }

   private static String take() {
      String id = pendingId;
      pendingId = null;
      return id;
   }

   public static Integer kindFor(boolean status, boolean special) {
      String id = take();
      if (id != null && !id.isEmpty() && RocoCost.isRoco(id)) {
         RocoScripts.MoveMeta meta = RocoScripts.move(id);
         return meta != null && meta.defend() ? 3 : status ? 2 : (special ? 1 : 0);
      } else {
         return null;
      }
   }

   public static Integer kindOf(MoveTemplate template) {
      if (template == null) {
         return null;
      } else {
         Object cat = template.getDamageCategory();
         stashTemplate(template);
         return kindFor(isStatusCategory(cat), isSpecialCategory(cat));
      }
   }

   public static boolean isStatusCategory(Object category) {
      return category == DamageCategories.INSTANCE.getSTATUS();
   }

   public static boolean isSpecialCategory(Object category) {
      return category == DamageCategories.INSTANCE.getSPECIAL();
   }
}
