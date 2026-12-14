package com.globalbattle.rules;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.data.RocoScripts;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class RocoMoveGate {
   private static final int LOG_CAP = 8;
   private static final Set<String> LOGGED = new HashSet();
   private static int logged;

   // These moves remain executable for existing saves. Keep this acquisition
   // rule separate from blockedByName(), which is also used to admit a battle.
   private static final Set<String> SIGNATURE = Set.of(
         "jifenglianxi", "jifengwolun", "menghuitongnian", "wanduzhenyu", "guoshanche",
         "enianjiaohuan", "huangwuzhishi", "shenglongkuangzhan", "zuohaoshi", "chidushi");

   public static boolean signature(String id) {
      return id != null && SIGNATURE.contains(id.toLowerCase(Locale.ROOT));
   }

   private RocoMoveGate() {
   }

   public static boolean blocked(MoveTemplate t) {
      return t != null && blockedByName(t.getName());
   }

   public static boolean blockedByName(String name) {
      return blockedByName(name, SystemSwitches.rocoBattleSystem());
   }

   public static boolean blockedByName(String name, boolean roco) {
      try {
         if (name != null && !name.isEmpty()) {
            String id = name.toLowerCase(Locale.ROOT);
            if(id.equals("yuanlichongji") || id.equals("jueneng"))return true;
            RocoScripts.MoveMeta meta = RocoScripts.move(id, roco ? ModeProfileResolver.Mode.ROCO : ModeProfileResolver.Mode.POKEMON);
            if (meta != null) {
               if (roco) {
                  if (meta.vanillaOnly()) {
                     return true;
                  }
               } else if (meta.rocoOnly()) {
                  return true;
               }
            }

            return roco && RocoNativeSides.vanillaOnly(id);
         } else {
            return false;
         }
      } catch (Throwable var4) {
         return false;
      }
   }

   public static String refusal() {
      return SystemSwitches.rocoBattleSystem() ? "开着「洛克王国对战系统」时不能学这条招：" : "关掉「洛克王国对战系统」时不能学这条招：";
   }

   public static String sideOf(String name) {
      try {
         String id = name == null ? "" : name.toLowerCase(Locale.ROOT);
         RocoScripts.MoveMeta meta = RocoScripts.move(id);
         if (meta != null && meta.side() != null && !meta.side().isEmpty()) {
            return meta.side();
         } else {
            return RocoNativeSides.vanillaOnly(id) ? "vanilla" : "both";
         }
      } catch (Throwable var3) {
         return "both";
      }
   }

   public static void noteBlocked(String via, String moveName) {
      try {
         String key = via + "|" + moveName;
         synchronized(LOGGED) {
            if (logged >= 8 || LOGGED.contains(key)) {
               return;
            }

            LOGGED.add(key);
            ++logged;
         }

         boolean roco = SystemSwitches.rocoBattleSystem();
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 这条招不归当前这套玩法 途径={} 招式={} 归属={} 洛克玩法={}", new Object[]{via, moveName, sideOf(moveName), roco});
      } catch (Throwable var6) {
      }

   }
}
