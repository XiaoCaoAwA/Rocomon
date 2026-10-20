package com.globalbattle.ban;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.battles.BattleStartedEvent;
import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.battles.BattleSide;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.rules.MonRules;
import com.globalbattle.rules.RocoMoveGate;
import com.globalbattle.settings.ModePolicy;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

public final class RocoBattleGate {
   private static boolean registered;

   private RocoBattleGate() {
   }

   public static synchronized void register() {
      if (!registered) {
         registered = true;
         CobblemonEvents.BATTLE_STARTED_PRE.subscribe(Priority.HIGHEST, RocoBattleGate::onPreStart);
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克模式开战隔离已注册。");
      }
   }

   private static void onPreStart(BattleStartedEvent.Pre var0) {
      if (!ModePolicy.roco(var0.getBattle().getFormat())) {
         MonRules.scan(var0.getBattle());
      } else {
         try {
            for(BattleSide var2 : var0.getBattle().getSides()) {
               for(BattleActor var6 : var2.getActors()) {
                  for(BattlePokemon var8 : var6.getPokemonList()) {
                     Pokemon var9 = var8 == null ? null : var8.getOriginalPokemon();
                     if (var9 != null) {
                        MonRules.forget(var9);
                        String var10 = null;
                        if (!MonRules.isRocoSide(var9)) {
                           var10 = "宝可梦精灵暂不能参加洛克模式对战，请更换队伍或关闭洛克对战开关。";
                        } else {
                           ItemStack var11 = var9.heldItem();
                           if (var11 != null && !var11.isEmpty()) {
                              String var12 = BuiltInRegistries.ITEM.getKey(var11.getItem()).toString();
                              if (!RocoHeldItems.allowed(var12)) {
                                 var10 = "洛克模式禁止此携带物：" + var12 + "，请先取下。";
                              }
                           }

                           if (var10 == null && !MonRules.usesRocoRules(var9)) {
                              var10 = "招式或特性不符合洛克模式规则：" + MonRules.reason(var9);
                           }

                           if (var10 == null && var9.getMoveSet() != null) {
                              for(Move var13 : var9.getMoveSet().getMoves()) {
                                 if (var13 != null && RocoMoveGate.blockedByName(var13.getName())) {
                                    var10 = "此招式仅能用于宝可梦模式：" + var13.getName();
                                    break;
                                 }
                              }
                           }
                        }

                        if (var10 != null) {
                           reject(var0, var10);
                           return;
                        }
                     }
                  }
               }
            }

            MonRules.scan(var0.getBattle());
         } catch (Throwable var14) {
            GlobalBattleCoreMod.LOGGER.error("[Rocomon] 洛克开战检查失败，已阻止本次开战。", var14);
            reject(var0, "洛克模式开战检查失败，请查看服务端日志。");
         }

      }
   }

   private static void reject(BattleStartedEvent.Pre var0, String var1) {
      MutableComponent var2 = Component.literal("[Rocomon] " + var1);
      var0.setReason(var2);
      var0.cancel();

      for(BattleSide var4 : var0.getBattle().getSides()) {
         for(BattleActor var8 : var4.getActors()) {
            var8.sendMessage(var2);
         }
      }

   }
}
