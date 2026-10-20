package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.globalbattle.GlobalBattleCoreMod;

public final class WeatherUpkeepWait {
   private static int logged;

   private WeatherUpkeepWait() {
   }

   public static float secondsFor(BattleMessage message, float seconds) {
      if (message == null) {
         return seconds;
      } else {
         boolean upkeep;
         try {
            upkeep = message.hasOptionalArgument("upkeep");
         } catch (RuntimeException var4) {
            return seconds;
         }

         if (!upkeep) {
            return seconds;
         } else {
            if (logged < 3) {
               ++logged;
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 天气 upkeep 行不再等待 原秒={}", seconds);
            }

            return 0.0F;
         }
      }
   }
}
