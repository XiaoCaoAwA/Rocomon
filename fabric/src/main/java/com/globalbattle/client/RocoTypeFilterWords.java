package com.globalbattle.client;

import com.globalbattle.util.Ids;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;

public final class RocoTypeFilterWords {
   static final String KEY_HEAD = "rocomon.type.filter.";

   private RocoTypeFilterWords() {
   }

   public static List<String> rocoFilterIds() {
      return new ArrayList(RocoTypeMatchup.rocoAttackers());
   }

   public static String wordFor(String id) {
      if (!RocoTypeMatchup.isRocoName(id)) {
         return null;
      } else {
         String key = "rocomon.type.filter." + Ids.toId(id);
         String word = Component.translatable(key).getString();
         return word != null && !word.isEmpty() && !key.equals(word) ? word : null;
      }
   }
}
