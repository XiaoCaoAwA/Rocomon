package com.globalbattle.ban;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.abilities.Ability;
import com.cobblemon.mod.common.api.abilities.AbilityPool;
import com.cobblemon.mod.common.api.abilities.AbilityTemplate;
import com.cobblemon.mod.common.api.abilities.PotentialAbility;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.entity.SpawnEvent;
import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.api.moves.MoveSet;
import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.pokemon.moves.Learnset;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.FormData;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.Species;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.rules.MonRules;
import com.globalbattle.rules.SystemSwitches;
import com.globalbattle.util.Ids;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public final class RocoWildFix {
   private static int logged;
   private static int broken;
   private static int refused;
   private static int spawnOff;
   private static boolean registered;

   private RocoWildFix() {
   }

   public static synchronized void register() {
      if (!registered) {
         registered = true;
         CobblemonEvents.ENTITY_SPAWN.subscribe(Priority.HIGHEST, RocoWildFix::onSpawn);
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克野生合规闸已注册（改写 + 换无可换就不生成）。");
      }
   }

   public static int rewrite(Pokemon var0) {
      // 野外生成始终保留宝可梦模式基础资料；洛克资料只在玩家使用/查看时由模式适配层读取。
      if (false && var0 != null && SystemSwitches.rocoBattleSystem() && MonRules.isRocoSide(var0)) {
         RocoBanlist var1 = RocoBanlist.current();
         if (var1.loaded() && var0 != null) {
            int var2 = fixAbility(var1, var0) + fixMoves(var1, var0) + fixItem(var1, var0);
            if (var2 > 0 && logged < 8) {
               ++logged;
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 野生合规改写 精灵={} 特性={} 改了几处={} 换无可换={}", new Object[]{speciesOf(var0), var0.getAbility() == null ? "?" : var0.getAbility().getName(), var2, abilityStillBanned(var1, var0)});
            }

            return var2;
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }

   private static int fixAbility(RocoBanlist var0, Pokemon var1) {
      Ability var2 = var1.getAbility();
      if (var2 != null && var0.bannedAbility(var2.getName())) {
         FormData var3 = var1.getForm();
         AbilityPool var4 = var3 == null ? null : var3.getAbilities();
         if (var4 == null) {
            return 0;
         } else {
            for(PotentialAbility var6 : var4) {
               AbilityTemplate var7 = var6 == null ? null : var6.getTemplate();
               if (var7 != null && !var0.bannedAbility(var7.getName())) {
                  var1.updateAbility(var7.create(false, var6.getPriority()));
                  return 1;
               }
            }

            return 1;
         }
      } else {
         return 0;
      }
   }

   private static int fixMoves(RocoBanlist var0, Pokemon var1) {
      MoveSet var2 = var1.getMoveSet();
      if (var2 == null) {
         return 0;
      } else {
         List<Move> var3 = var2.getMovesWithNulls();
         HashSet var4 = new HashSet();
         int var5 = 0;

         for(Move var7 : var3) {
            if (var7 != null) {
               var4.add(Ids.toId(var7.getName()));
               if (var0.bannedMove(var7.getName())) {
                  ++var5;
               }
            }
         }

         if (var5 == 0) {
            return 0;
         } else {
            List<MoveTemplate> var14 = candidates(var1);
            int var15 = 0;

            for(int var8 = 0; var8 < var3.size(); ++var8) {
               Move var9 = (Move)var3.get(var8);
               if (var9 != null && var0.bannedMove(var9.getName())) {
                  MoveTemplate var10 = null;

                  for(MoveTemplate var12 : var14) {
                     if (var12 != null && !var0.bannedMove(var12.getName())) {
                        String var13 = Ids.toId(var12.getName());
                        if (!var13.isEmpty() && var4.add(var13)) {
                           var10 = var12;
                           break;
                        }
                     }
                  }

                  var2.setMove(var8, var10 == null ? null : var10.create());
                  ++var15;
               }
            }

            if (var15 > 0) {
               var2.update();
            }

            return var15;
         }
      }
   }

   private static List<MoveTemplate> candidates(Pokemon var0) {
      FormData var1 = var0.getForm();
      Learnset var2 = var1 == null ? null : var1.getMoves();
      if (var2 == null) {
         return List.of();
      } else {
         LinkedHashSet var3 = new LinkedHashSet();

         try {
            var3.addAll(var2.getLevelUpMovesUpTo(Math.max(1, var0.getLevel())));
         } catch (Throwable var5) {
         }

         var3.addAll(var2.getAllLegalMoves());
         return new ArrayList(var3);
      }
   }

   private static int fixItem(RocoBanlist var0, Pokemon var1) {
      ItemStack var2 = var1.heldItem();
      if (var2 != null && !var2.isEmpty()) {
         if (!var0.bannedItem(BuiltInRegistries.ITEM.getKey(var2.getItem()).getPath())) {
            return 0;
         } else {
            var1.setHeldItem$common(ItemStack.EMPTY);
            return 1;
         }
      } else {
         return 0;
      }
   }

   private static boolean abilityStillBanned(RocoBanlist var0, Pokemon var1) {
      Ability var2 = var1.getAbility();
      return var2 != null && var0.bannedAbility(var2.getName());
   }

   private static void onSpawn(SpawnEvent<?> var0) {
      try {
         Entity var2 = var0.getEntity();
         if (!(var2 instanceof PokemonEntity)) {
            return;
         }

         PokemonEntity var1 = (PokemonEntity)var2;
         Pokemon var6 = var1.getPokemon();
         if (var6 == null) {
            return;
         }

         String var3 = namespaceOf(var6);
         if (!var3.isEmpty() && !SystemSwitches.allowsSpawn(MonRules.isRocoSide(var6))) {
            var0.cancel();
            if (spawnOff < 6) {
               ++spawnOff;
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 野生不再生成（刷新开关关着） 精灵={} 命名空间={} 第 {} 次", new Object[]{speciesOf(var6), var3, spawnOff});
            }

            return;
         }

         if (!SystemSwitches.rocoBattleSystem() || !MonRules.isRocoSide(var6)) {
            return;
         }

         RocoBanlist var4 = RocoBanlist.current();
         if (!var4.loaded()) {
            return;
         }

         if (!abilityStillBanned(var4, var6)) {
            return;
         }

         var0.cancel();
         if (refused < 8) {
            ++refused;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 野生不再生成（特性换无可换） 精灵={} 特性={} 第 {} 次", new Object[]{speciesOf(var6), var6.getAbility().getName(), refused});
         }
      } catch (Throwable var5) {
         if (broken++ < 2) {
            GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 野生合规闸异常，本次放行。原因: {}", String.valueOf(var5));
         }
      }

   }

   private static String namespaceOf(Pokemon var0) {
      try {
         Species var1 = var0.getSpecies();
         if (var1 == null) {
            return "";
         } else {
            ResourceLocation var2 = var1.getResourceIdentifier();
            return var2 == null ? "" : var2.getNamespace();
         }
      } catch (Throwable var3) {
         if (broken++ < 2) {
            GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 读物种命名空间失败，本次按放行处理。原因: {}", String.valueOf(var3));
         }

         return "";
      }
   }

   private static String speciesOf(Pokemon var0) {
      FormData var1 = var0.getForm();
      if (var1 != null && var1.getName() != null) {
         return var1.getName();
      } else {
         return var0.getSpecies() == null ? "?" : String.valueOf(var0.getSpecies().getName());
      }
   }
}
