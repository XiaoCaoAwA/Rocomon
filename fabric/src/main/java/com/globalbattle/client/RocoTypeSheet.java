package com.globalbattle.client;

import com.globalbattle.GlobalBattleCoreMod;
import java.io.InputStream;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

public final class RocoTypeSheet {
   public static final ResourceLocation BIG = ResourceLocation.fromNamespaceAndPath("cobblemon", "textures/gui/types.png");
   public static final ResourceLocation SMALL = ResourceLocation.fromNamespaceAndPath("cobblemon", "textures/gui/types_small.png");
   private static int bigWidth = -2;
   private static int smallWidth = -2;
   private static boolean logged;

   private RocoTypeSheet() {
   }

   public static int bigWidth() {
      if (bigWidth == -2) {
         bigWidth = measure(BIG);
      }

      return bigWidth;
   }

   public static int smallWidth() {
      if (smallWidth == -2) {
         smallWidth = measure(SMALL);
      }

      return smallWidth;
   }

   public static void logOnce(String why) {
      if (!logged) {
         if (bigWidth() >= 0 && smallWidth() >= 0) {
            logged = true;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 属性图集运行时实测 大图集={}px宽 小图集={}px宽 大图集列数={}（源树那份是 1296/648 = 36 列） 触发点={} ⇒ 洛克系排在第 18~35 列，只有大图集真到 1296 才取得到", new Object[]{bigWidth, smallWidth, bigWidth / 36, why});
         }
      }
   }

   private static int measure(ResourceLocation id) {
      try {
         Minecraft client = Minecraft.getInstance();
         if (client == null) {
            return -1;
         } else {
            Optional<Resource> res = client.getResourceManager().getResource(id);
            if (res.isEmpty()) {
               return -1;
            } else {
               InputStream in = ((Resource)res.get()).open();

               int var9;
               label64: {
                  try {
                     byte[] head = in.readNBytes(24);
                     if (head.length >= 24 && head[0] == -119 && head[1] == 80) {
                        var9 = (head[16] & 255) << 24 | (head[17] & 255) << 16 | (head[18] & 255) << 8 | head[19] & 255;
                        break label64;
                     }

                     var9 = -1;
                  } catch (Throwable var7) {
                     if (in != null) {
                        try {
                           in.close();
                        } catch (Throwable var6) {
                           var7.addSuppressed(var6);
                        }
                     }

                     throw var7;
                  }

                  if (in != null) {
                     in.close();
                  }

                  return var9;
               }

               if (in != null) {
                  in.close();
               }

               return var9;
            }
         }
      } catch (Throwable var8) {
         return -1;
      }
   }
}
