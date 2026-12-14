package com.globalbattle;

import com.globalbattle.ban.RocoBattleGate;
import com.globalbattle.ban.RocoWildFix;
import com.globalbattle.battle.BattleObserver;
import com.globalbattle.battle.FormeChangeVisuals;
import com.globalbattle.command.GlobalBattleCommand;
import com.globalbattle.config.GlobalRulesConfig;
import com.globalbattle.net.BattleNetworking;
import com.globalbattle.net.CaptureBurstS2C;
import com.globalbattle.types.RocoTypes;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GlobalBattleCoreMod implements ModInitializer {
   public static final String MOD_ID = "rocomon";
   public static final Logger LOGGER = LoggerFactory.getLogger("rocomon");
   private static GlobalRulesConfig config;
   private static volatile boolean degraded;

   public void onInitialize() {
      BloodlinePotions.init();
      ArcaneCauldronBlock.register();
      com.globalbattle.items.WishingStars.register();
      GuluBalls.register();
      CaptureBurstS2C.register();
      com.globalbattle.net.WishImpactS2C.register();
      com.globalbattle.net.ChromaUvSync.register();
      WildChroma.register();
      com.globalbattle.battle.PollutionBattle.init();
      SkillStones.init();
      com.globalbattle.battle.RocoEffectLog.init();
      com.globalbattle.net.Wish.init();
      LOGGER.info("[Rocomon] 全局战斗核心加载中(Cobblemon 1.8.x 适配)...");

      try {
         net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server,manager,success)->{if(success)com.globalbattle.data.ModeDataPacks.reload(manager);});
         RocoTypes.registerAll();
         GlobalRulesConfig.reloadFromDisk();
         com.globalbattle.config.ModeEffectsConfig.reload();
         config = GlobalRulesConfig.current();
         BattleNetworking.registerPayloads();
         BattleObserver.register();
         FormeChangeVisuals.register();
         RocoBattleGate.register();
         RocoWildFix.register();
         GlobalBattleCommand.register();
      } catch (Throwable t) {
         degraded = true;
         LOGGER.error("[Rocomon] 初始化失败,本模组已自动禁用(不影响游戏启动)。原因: {}", t.toString(), t);
         return;
      }

      LOGGER.info("[Rocomon] 全局战斗核心加载完成。当前配置: enabled={}, turnCap.max={}", config.enabled, config.turnCap == null ? "-" : config.turnCap.maxTurns);
   }

   public static boolean isDegraded() {
      return degraded;
   }

   public static GlobalRulesConfig config() {
      return config;
   }

   public static void reloadConfig() {
      if (degraded) {
         LOGGER.warn("[Rocomon] 模组处于禁用状态(初始化失败),reload 不生效。");
      } else {
         GlobalRulesConfig.reloadFromDisk();
         com.globalbattle.config.ModeEffectsConfig.reload();
         config = GlobalRulesConfig.current();
      }
   }

   static {
      config = GlobalRulesConfig.DEFAULTS;
   }
}

