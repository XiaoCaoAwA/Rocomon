package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.settings.BattleSystemAccess;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import com.globalbattle.settings.PlayerModes;
import com.cobblemon.mod.common.battles.actor.PlayerBattleActor;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

public final class RocoGateSync {
   static final String LINE_PREFIX = ">eval globalThis.__gbRocoOn=";
   static final String NIGHT_PREFIX = ">eval globalThis.__gbRocoNight=";
   static final String GRASS_PREFIX = ">eval globalThis.__gbRocoGrass=";
   private static final TagKey<Biome>[] GRASS_TAGS;
   private static final Map<PokemonBattle, Integer> SEEN;
   private static int logged;
   private static int broken;

   private RocoGateSync() {
   }

   public static void sync(PokemonBattle var0) {
      if (var0 != null) {
         boolean var1 = com.globalbattle.settings.ModePolicy.roco(var0.getFormat());

         try {
            int var2 = (var1 ? 1 : 0) | (night(var0) ? 2 : 0) | (grassland(var0) ? 4 : 0);
            Integer var3 = (Integer)SEEN.get(var0);
            if (var3 != null && var3 == var2) {
               return;
            }

            SEEN.put(var0, var2);
            if (var3 == null) var0.writeShowdownAction(new String[]{">eval battle.__gbModeEffects=" + com.globalbattle.config.ModeEffectsConfig.snapshot(var0, var1)});
            StringBuilder sides = new StringBuilder("{");
            int sideIndex = 1;
            for (var side : var0.getSides()) {
               boolean roco = var1;
               for (var actor : side.getActors()) {
                  if (actor instanceof PlayerBattleActor player && player.getEntity() instanceof ServerPlayer serverPlayer) {
                     roco = var1;
                     break;
                  }
               }
               if (sideIndex > 1) sides.append(',');
               sides.append("p").append(sideIndex).append(':').append(roco);
               sideIndex++;
            }
            sides.append('}');
            var0.writeShowdownAction(new String[]{">eval (()=>{battle.__gbRocoSides=" + sides + ";battle.__gbRocoEnabled=" + var1 + ";battle.__gbRocoNight=" + ((var2 & 2) != 0) + ";battle.__gbRocoGrass=" + ((var2 & 4) != 0) + ";const gate=battle.dex.conditions.get('rocosystemgate');if(gate.exists)gate.install(battle);})()"});
            if (logged++ < 6) {
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 总闸与环境已推进引擎 洛克玩法={} 入夜={} 草系环境={} 累计={} 场", new Object[]{(var2 & 1) != 0, (var2 & 2) != 0, (var2 & 4) != 0, SEEN.size()});
            }
         } catch (Throwable var4) {
            SEEN.remove(var0);
            if (broken++ < 2) {
               GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 总闸推进引擎失败，这一场按洛克玩法照旧处理、两份环境按「不是」处理。原因: {}", String.valueOf(var4));
            }
         }

      }
   }

   private static ServerPlayer anchor(PokemonBattle var0) {
      List var1 = var0.getPlayers();
      return var1.isEmpty() ? null : (ServerPlayer)var1.get(0);
   }

   private static boolean night(PokemonBattle var0) {
      ServerPlayer var1 = anchor(var0);
      if (var1 == null) {
         return false;
      } else {
         Level var2 = var1.level();
         if (var2 == null) {
            return false;
         } else {
            long var3 = var2.getDayTime() % 24000L;
            if (var3 < 0L) {
               var3 += 24000L;
            }

            return var3 >= 12000L && var3 < 18000L;
         }
      }
   }

   private static boolean grassland(PokemonBattle var0) {
      ServerPlayer var1 = anchor(var0);
      if (var1 == null) {
         return false;
      } else {
         Level var2 = var1.level();
         if (var2 == null) {
            return false;
         } else {
            Holder var3 = var2.getBiome(var1.blockPosition());

            for(TagKey var7 : GRASS_TAGS) {
               if (var3.is(var7)) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   static {
      GRASS_TAGS = new TagKey[]{TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("cobblemon", "is_grassland")), TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("cobblemon", "is_floral")), TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("cobblemon", "is_shrubland")), TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("cobblemon", "is_lush"))};
      SEEN = Collections.synchronizedMap(new WeakHashMap());
   }
}


