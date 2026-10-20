package com.globalbattle.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MoveTextWrap {
   private MoveTextWrap() {
   }

   public static List<String> wrap(String text, Width width, int budget) {
      if (text != null && !text.isEmpty()) {
         List<String> lines = new ArrayList();
         StringBuilder line = new StringBuilder();

         for(String word : text.split(" ", -1)) {
            for(String piece : hardSplit(word, width, budget)) {
               if (line.length() == 0) {
                  line.append(piece);
               } else {
                  String var10001 = String.valueOf(line);
                  if (width.of(var10001 + " " + piece) > budget) {
                     lines.add(line.toString());
                     line.setLength(0);
                     line.append(piece);
                  } else {
                     line.append(' ').append(piece);
                  }
               }
            }
         }

         if (line.length() > 0) {
            lines.add(line.toString());
         }

         return lines;
      } else {
         return Collections.emptyList();
      }
   }

   private static List<String> hardSplit(String word, Width width, int budget) {
      List<String> pieces = new ArrayList();
      if (!word.isEmpty() && width.of(word) > budget) {
         int end;
         for(int start = 0; start < word.length(); start = end) {
            for(end = start + 1; end < word.length() && width.of(word.substring(start, end + 1)) <= budget; ++end) {
            }

            pieces.add(word.substring(start, end));
         }

         return pieces;
      } else {
         pieces.add(word);
         return pieces;
      }
   }

   public interface Width {
      int of(String var1);
   }
}
