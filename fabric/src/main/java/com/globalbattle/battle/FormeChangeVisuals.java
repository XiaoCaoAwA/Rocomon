package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.ActorType;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.battles.model.actor.EntityBackedBattleActor;
import com.cobblemon.mod.common.api.entity.pokemon.MocKEffect;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.battles.instruction.FormeChangeEvent;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.net.messages.client.battle.BattleInitializePacket;
import com.cobblemon.mod.common.net.messages.client.battle.BattleTransformPokemonPacket;
import com.cobblemon.mod.common.pokemon.FormData;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.Species;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.config.GlobalRulesConfig;
import com.globalbattle.util.Ids;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Pair;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public final class FormeChangeVisuals {
   private static boolean registered;
   private static final Map<UUID, Pending> PENDING_RESTORE = new ConcurrentHashMap();

   private FormeChangeVisuals() {
   }

   public static synchronized void register() {
      if (!registered) {
         registered = true;
         CobblemonEvents.FORME_CHANGE.subscribe(FormeChangeVisuals::onFormeChange);
         ServerTickEvents.END_SERVER_TICK.register((ServerTickEvents.EndTick)(server) -> sweepEndedBattles());
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 形变外观同步已注册(CobblemonEvents.FORME_CHANGE + 战斗结束退化还原轮询)。");
      }
   }

   private static void sweepEndedBattles() {
      if (!PENDING_RESTORE.isEmpty()) {
         List<PokemonBattle> done = new ArrayList();

         for(Pending p : PENDING_RESTORE.values()) {
            PokemonBattle b = p.battle();
            if (b != null && !done.contains(b) && b.getEnded()) {
               done.add(b);
            }
         }

         for(PokemonBattle b : done) {
            try {
               restoreDevolutions(b);
            } catch (Exception e) {
               GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 战斗结束退化还原失败", e);
            }
         }

      }
   }

   private static void restoreDevolutions(PokemonBattle battle) {
      if (battle != null) {
         try {
            for(BattleActor actor : battle.getActors()) {
               if (actor != null) {
                  boolean wild = actor.getType() == ActorType.WILD;
                  if (actor instanceof EntityBackedBattleActor) {
                     EntityBackedBattleActor<?> backed = (EntityBackedBattleActor)actor;
                     LivingEntity var6 = backed.getEntity();
                     if (var6 instanceof PokemonEntity) {
                        PokemonEntity pe = (PokemonEntity)var6;
                        clearMock(pe);
                     }
                  }

                  List<BattlePokemon> list = actor.getPokemonList();
                  if (list != null) {
                     for(BattlePokemon bp : list) {
                        if (bp != null) {
                           PokemonEntity pe = bp.getEntity();
                           if (pe != null) {
                              clearMock(pe);
                           }

                           Pokemon eff = bp.getEffectedPokemon();
                           if (eff != null) {
                              Pending pending = (Pending)PENDING_RESTORE.remove(eff.getUuid());
                              Species before = pending == null ? null : pending.before();
                              if (!wild && before != null && eff.getSpecies() != before) {
                                 Species from = eff.getSpecies();
                                 int hp0 = eff.getCurrentHealth();
                                 int max0 = eff.getMaxHealth();
                                 String ivs0 = String.valueOf(eff.getIvs());
                                 String evs0 = String.valueOf(eff.getEvs());
                                 eff.setSpecies(before);
                                 GlobalBattleCoreMod.LOGGER.info("[Rocomon] 战斗结束还原退化 {} → {}：Java 上限={}→{} 当前血量={}→{} 个体值={}→{} 努力值={}→{}（后两对必须逐字相同，不同就是引擎改了它）", new Object[]{from, before, max0, eff.getMaxHealth(), hp0, eff.getCurrentHealth(), ivs0, String.valueOf(eff.getIvs()), evs0, String.valueOf(eff.getEvs())});
                              }
                           }
                        }
                     }
                  }
               }
            }

            PENDING_RESTORE.values().removeIf((p) -> p.battle() == battle);
         } catch (Exception e) {
            GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 战斗结束退化还原失败", e);
         }

      }
   }

   private static void clearMock(PokemonEntity entity) {
      try {
         if (!(entity.getEffects().getMockEffect() instanceof MenghuaFormEffect)) {
            return;
         }

         entity.getEffects().setMockEffect((MocKEffect)null);
         entity.refreshDimensions();
         GlobalBattleCoreMod.LOGGER.debug("[Rocomon] 野生假身已收回: {}", entity.getUUID());
      } catch (Throwable t) {
         GlobalBattleCoreMod.LOGGER.debug("[Rocomon] 收回野生假身失败", t);
      }

   }

   private static void onFormeChange(FormeChangeEvent ev) {
      String pnx = null;

      try {
         if (ev == null) {
            return;
         }

         if (!GlobalRulesConfig.current().enabled) {
            return;
         }

         pnx = ev.getPnx();
         String forme = ev.getFormeName();
         BattlePokemon pokemon = ev.getPokemon();
         if (pokemon == null || forme == null || forme.isBlank()) {
            return;
         }

         PokemonBattle battle = ev.getBattle();
         if (battle == null || pnx == null) {
            return;
         }

         Pair<BattleActor, ?> slot = battle.getActorAndActiveSlotFromPNX(pnx);
         BattleActor actor = slot == null ? null : (BattleActor)slot.getFirst();
         if (actor == null) {
            return;
         }

         boolean wild = actor.getType() == ActorType.WILD;
         PokemonProperties target = PokemonProperties.Companion.parse(forme);
         if (target == null || target.getSpecies() == null || target.getSpecies().isBlank()) {
            return;
         }

         Pokemon eff = pokemon.getEffectedPokemon();
         if (eff == null) return;
         // Cobblemon dispatches the same event for Mega and ordinary forms.
         // A form-only change must never replace the renderer with our devolution mock.
         String raw = target.getSpecies();
         Species resolved = lookup(raw);
         if (resolved == null) {
            GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 形变目标 \"{}\" 在本体里查不到物种，外观保持不变。", forme);
            return;
         }

         if (!raw.contains(":")) {
            target.setSpecies(resolved.getResourceIdentifier().toString());
         }

         Species current = eff.getSpecies();
         Pending active = PENDING_RESTORE.get(eff.getUuid());
         boolean tracked = active != null && active.battle() == battle;
         boolean reverting = tracked && resolved == (wild ? current : active.before());
         if (!reverting && (current == resolved || !lowerStage(eff, resolved))) return;
         FormData devolvedForm = resolved.getStandardForm();
         int beforeMax = eff.getMaxHealth();
         Species preSpecies = eff.getSpecies();
         if (!wild && eff.getSpecies() != resolved) {
            eff.setSpecies(resolved);
            int afterMax = eff.getMaxHealth();
            if (afterMax > 0 && eff.getCurrentHealth() > afterMax) {
               eff.setCurrentHealth(afterMax);
            }
         }

         PENDING_RESTORE.putIfAbsent(eff.getUuid(), new Pending(battle, eff, wild ? null : preSpecies));

         PokemonEntity entity = pokemon.getEntity();
         if (entity == null) {
            GlobalBattleCoreMod.LOGGER.debug("[Rocomon] 形变 {} 没有可用的参战实体，只落数值。", pnx);
            return;
         }

         float beforeWidth = entity.getBbWidth();
         float beforeHeight = entity.getBbHeight();
         float mockScale = devolvedForm == null ? 1.0F : devolvedForm.getBaseScale() * entity.getPokemon().getEffectiveScale();
         entity.getEffects().setMockEffect(new MenghuaFormEffect(target, mockScale));
         if (!exposesKnownSpecies(entity)) {
            entity.getEffects().setMockEffect((MocKEffect)null);
            entity.refreshDimensions();
            GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 形变目标 \"{}\" 挂上假身后仍取不到物种，外观保持不变。", forme);
            return;
         }

         entity.refreshDimensions();
         BattleInitializePacket.ActiveBattlePokemonDTO card = (new BattleTransformPokemonPacket(pnx, pokemon, target, true)).getUpdatedPokemon();
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 形变 {} → {}：退化前 Java 上限={} 退化后 Java 上限={} 当前血量={} 卡片血条={}/{} 碰撞盒 {}x{} → {}x{}（假身缩放 {}）", new Object[]{pnx, forme, beforeMax, eff.getMaxHealth(), eff.getCurrentHealth(), card.getHpValue(), card.getMaxHp(), beforeWidth, beforeHeight, entity.getBbWidth(), entity.getBbHeight(), mockScale});
         battle.sendSidedUpdate(actor, new BattleTransformPokemonPacket(pnx, pokemon, target, true), new BattleTransformPokemonPacket(pnx, pokemon, target, false), false);
      } catch (Exception e) {
         GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 形变外观同步失败 {}", pnx, e);
      }

   }

   private static boolean lowerStage(Pokemon pokemon, Species target) {
      var previous = pokemon.getPreEvolution();
      // Wild opponents keep their original species through consecutive stages.
      var seen = new java.util.HashSet<Species>();
      while (previous != null && previous.getSpecies() != null && seen.add(previous.getSpecies())) {
         if (previous.getSpecies() == target) return true;
         var form = previous.getForm();
         previous = form == null ? null : form.getPreEvolution();
      }
      return false;
   }

   private static Species lookup(String name) {
      if (name == null) {
         return null;
      } else {
         Species s = tryLookup(name);
         if (s == null) {
            s = tryLookup("cobblemon:" + name);
         }

         if (s == null) {
            s = tryLookup("cobblemon:" + Ids.toId(name));
         }

         return s;
      }
   }

   private static Species tryLookup(String id) {
      try {
         return PokemonSpecies.getByIdentifier(ResourceLocation.parse(id));
      } catch (RuntimeException var2) {
         return null;
      }
   }

   private static boolean exposesKnownSpecies(PokemonEntity entity) {
      try {
         return entity.getExposedSpecies() != null;
      } catch (Throwable var2) {
         return false;
      }
   }

   private static record Pending(PokemonBattle battle, Pokemon pokemon, Species before) {
   }
}
