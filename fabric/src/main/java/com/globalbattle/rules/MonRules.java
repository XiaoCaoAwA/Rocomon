package com.globalbattle.rules;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.battles.BattleSide;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.FormData;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.Species;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.ban.RocoBanlist;
import com.globalbattle.util.Ids;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class MonRules {
   private static final Map<Pokemon, Boolean> CACHE = Collections.synchronizedMap(new WeakHashMap());
   private static int logged;
   private static int broken;
   private static int scans;
   private static int splits;

   private MonRules() {
   }

   public static boolean usesRocoRules(Pokemon mon) {
      if (mon == null) {
         return false;
      } else if (!SystemSwitches.rocoBattleSystem()) {
         return false;
      } else {
         try {
            Boolean hit = (Boolean)CACHE.get(mon);
            if (hit != null) {
               return hit;
            } else {
               boolean roco = compute(mon);
               CACHE.put(mon, roco);
               return roco;
            }
         } catch (Throwable t) {
            if (broken++ < 2) {
               GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 归套判定异常，本次按宝可梦套处理。原因: {}", String.valueOf(t));
            }

            return false;
         }
      }
   }

   public static boolean hasRocoType(Pokemon mon) {
      if (mon == null) {
         return false;
      } else {
         try {
            Species sp = mon.getSpecies();
            if (sp == null) {
               return false;
            }

            for(ElementalType t : sp.getTypes()) {
               String id = t == null ? null : t.getShowdownId();
               if (id != null && id.length() > 4 && id.toLowerCase().startsWith("roco")) {
                  return true;
               }
            }
         } catch (Throwable var5) {
         }

         return false;
      }
   }

   public static void forget(Pokemon mon) {
      if (mon != null) {
         CACHE.remove(mon);
      }
   }

   public static boolean isRocoSide(Pokemon mon) {
      String ns = namespaceOf(mon);
      if (ns.isEmpty()) {
         return false;
      } else {
         return !"cobblemon".equals(ns) || hasRocoType(mon);
      }
   }

   public static int[] scan(PokemonBattle battle) {
      int mons = 0;
      int roco = 0;
      if (battle == null) {
         return new int[]{0, 0};
      } else {
         StringBuilder split = new StringBuilder();

         for(BattleSide side : battle.getSides()) {
            if (side != null) {
               BattleActor[] actors = side.getActors();
               if (actors != null) {
                  for(BattleActor actor : actors) {
                     if (actor != null) {
                        for(BattlePokemon bp : actor.getPokemonList()) {
                           Pokemon mon = bp == null ? null : bp.getOriginalPokemon();
                           if (mon != null) {
                              ++mons;
                              if (usesRocoRules(mon)) {
                                 ++roco;
                              }

                              String bad = splitBrained(mon);
                              if (bad != null && split.length() < 320) {
                                 split.append(bad).append(' ');
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         if (split.length() > 0 && splits++ < 40) {
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 开战账 种形不同家={} 只（累计报过 {} 场）：{} —— 这些交给 Showdown 的物种名走的是形态后缀那一档", new Object[]{count(split, ' '), splits, split});
         }

         if (scans++ < 6) {
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 归套扫描 参战宠={} 走洛克套={} 走宝可梦套={} 总闸={}", new Object[]{mons, roco, mons - roco, SystemSwitches.rocoBattleSystem()});
         }

         return new int[]{mons, roco};
      }
   }

   private static String splitBrained(Pokemon mon) {
      try {
         Species sp = mon.getSpecies();
         FormData form = mon.getForm();
         if (sp != null && form != null) {
            Species home = form.getSpecies();
            if (home != null && home != sp) {
               String var10000 = String.valueOf(sp.getResourceIdentifier());
               return "种=" + var10000 + " 形=" + form.getName() + "(属于 " + String.valueOf(home.getResourceIdentifier()) + ")";
            } else {
               return null;
            }
         } else {
            return null;
         }
      } catch (Throwable var4) {
         return null;
      }
   }

   private static int count(StringBuilder sb, char c) {
      int n = 0;

      for(int i = 0; i < sb.length(); ++i) {
         if (sb.charAt(i) == c) {
            ++n;
         }
      }

      return n;
   }

   public static String reason(Pokemon mon) {
      if (mon == null) {
         return "空引用 → 宝可梦套";
      } else if (!SystemSwitches.rocoBattleSystem()) {
         return "洛克玩法总闸关着 → 宝可梦套";
      } else {
         String ns = namespaceOf(mon);
         if (!isRocoSide(mon)) {
            return "物种命名空间 " + (ns.isEmpty() ? "读不出来" : ns) + " → 宝可梦套";
         } else {
            RocoBanlist list = RocoBanlist.current();
            if (list != null && list.loaded()) {
               String bad = firstIllegal(list, mon);
               if (bad != null) {
                  return bad + " → 宝可梦套";
               } else {
                  String var10000 = "cobblemon".equals(ns) ? "物种命名空间 " + ns + " 但系别是洛克系，" : "物种命名空间 " + ns + "，";
                  return var10000 + "招式/特性/道具合规 → 洛克套";
               }
            } else {
               return "禁名单没加载 → 洛克套（放行）";
            }
         }
      }
   }

   private static boolean compute(Pokemon mon) {
      if (!SystemSwitches.rocoBattleSystem()) {
         return false;
      } else if (!isRocoSide(mon)) {
         return false;
      } else {
         RocoBanlist list = RocoBanlist.current();
         if (list != null && list.loaded()) {
            return firstIllegal(list, mon) == null;
         } else {
            return true;
         }
      }
   }

   private static String firstIllegal(RocoBanlist list, Pokemon mon) {
      if (mon.getMoveSet() != null) {
         for(Move move : mon.getMoveSet().getMoves()) {
            if (move != null && list.bannedMove(move.getName())) {
               return "招式 " + Ids.toId(move.getName());
            }
         }
      }

      if (mon.getAbility() != null && list.bannedAbility(mon.getAbility().getName())) {
         return "特性 " + Ids.toId(mon.getAbility().getName());
      } else {
         ItemStack held = mon.heldItem();
         if (held != null && !held.isEmpty()) {
            String id = Ids.toId(BuiltInRegistries.ITEM.getKey(held.getItem()).getPath());
            if (list.bannedItem(id)) {
               return "道具 " + id;
            }
         }

         return null;
      }
   }

   private static String namespaceOf(Pokemon mon) {
      Species sp = mon.getSpecies();
      if (sp == null) {
         return "";
      } else {
         ResourceLocation id = sp.getResourceIdentifier();
         return id == null ? "" : id.getNamespace();
      }
   }

   public static boolean usesRocoRules(PokemonEntity entity) {
      return entity != null && usesRocoRules(entity.getPokemon());
   }
}
