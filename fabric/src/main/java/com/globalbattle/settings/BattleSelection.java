package com.globalbattle.settings;

import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.battles.model.actor.EntityBackedBattleActor;
import com.cobblemon.mod.common.battles.BattleActorErrors;
import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.battles.BattleSide;
import com.cobblemon.mod.common.battles.BattleStartError;
import com.cobblemon.mod.common.battles.BattleStartResult;
import com.cobblemon.mod.common.battles.ErroredBattleStart;
import com.cobblemon.mod.common.battles.actor.PlayerBattleActor;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.LoggerFactory;

public final class BattleSelection {
   private static final Map<UUID, Pending> PENDING = new HashMap();
   private static final ThreadLocal<Boolean> BYPASS = ThreadLocal.withInitial(() -> false);

   private BattleSelection() {
   }

   public static boolean bypass() {
      return (Boolean)BYPASS.get();
   }

   public static boolean hasPending(UUID var0) {
      return PENDING.values().stream().anyMatch((var1) -> var1.player().getUUID().equals(var0));
   }

   public static BattleStartResult select(BattleFormat var0, BattleSide var1, BattleSide var2, boolean var3) {
      ArrayList var4 = new ArrayList();

      for(BattleSide var6 : List.of(var1, var2)) {
         for(BattleActor var10 : var6.getActors()) {
            if (var10 instanceof PlayerBattleActor var11) {
               if (var11.getEntity() != null && !var4.contains(var11.getEntity())) {
                  var4.add(var11.getEntity());
               }
            }
         }
      }

      if (var4.size() != 1) {
         return start(var0, var1, var2, var3, ModePolicy.roco(var0));
      } else {
         ServerPlayer var12 = (ServerPlayer)var4.getFirst();
         if (PlayerModes.remembered(var12.getUUID())) {
            return start(var0, var1, var2, var3, PlayerModes.roco(var12.getUUID()));
         } else if (!ServerPlayNetworking.canSend(var12, ModeOffer.ID)) {
            return error("请安装同版本 Rocomon 客户端后选择对战模式。");
         } else {
            for(Pending var15 : new ArrayList<>(PENDING.values())) {
               if (var15.player().getUUID().equals(var12.getUUID())) {
                  cancel(var15, "已取消上一场待确认对战。");
               }
            }

            DeferredBattleStart var14 = new DeferredBattleStart();
            Pending var16 = new Pending(UUID.randomUUID(), var12, var0, var1, var2, var3, var14, System.currentTimeMillis() + 90000L);
            PENDING.put(var16.token(), var16);
            ServerPlayNetworking.send(var12, new ModeOffer(var16.token(), PlayerModes.roco(var12.getUUID())));
            return var14;
         }
      }
   }

   private static BattleStartResult start(BattleFormat var0, BattleSide var1, BattleSide var2, boolean var3, boolean var4) {
      if (var4) {
         String var5 = (String)ModePolicy.with(true, () -> {
            for(BattleSide side : List.of(var1, var2)) {
               for(BattleActor var7 : side.getActors()) {
                  for(BattlePokemon var9 : var7.getPokemonList()) {
                     Pokemon var10 = var9 == null ? null : var9.getOriginalPokemon();
                     if (var10 != null) {
                        String var11 = BattleSystemAccess.problem(var10);
                        if (var11 != null) {
                           return var11;
                        }
                     }
                  }
               }
            }

            return null;
         });
         if (var5 != null) {
            return error(var5);
         }
      }

      BYPASS.set(true);

      BattleStartResult var9;
      try {
         var9 = (BattleStartResult)ModePolicy.with(var4, () -> BattleRegistry.startBattle(ModePolicy.format(var0, var4), var1, var2, var3));
      } finally {
         BYPASS.remove();
      }

      return var9;
   }

   public static void answer(ServerPlayer var0, ModeAnswer var1) {
      Pending var2 = (Pending)PENDING.get(var1.token());
      if (var2 != null && var2.player().getUUID().equals(var0.getUUID())) {
         if (!var1.accept()) {
            cancel(var2, "已取消对战。");
         } else if (System.currentTimeMillis() > var2.deadline()) {
            cancel(var2, "模式选择已超时，请重新发起对战。");
         } else {
            for(BattleSide var4 : List.of(var2.a(), var2.b())) {
               for(BattleActor var8 : var4.getActors()) {
                  if (var8 instanceof EntityBackedBattleActor) {
                     EntityBackedBattleActor var9 = (EntityBackedBattleActor)var8;
                     if (var9.getEntity() == null || !var9.getEntity().isAlive() || var9.getEntity().isRemoved()) {
                        cancel(var2, "参战对象已离开，已取消对战。");
                        return;
                     }
                  }

                  if (var8 instanceof EntityBackedBattleActor) {
                     EntityBackedBattleActor var13 = (EntityBackedBattleActor)var8;
                     LivingEntity var11 = var13.getEntity();
                     if (var11 instanceof PokemonEntity) {
                        PokemonEntity var10 = (PokemonEntity)var11;
                        if (var10.isBattling()) {
                           cancel(var2, "对方已进入另一场战斗，请重新发起对战。");
                           return;
                        }
                     }
                  }

                  if (var8.getPokemonList().stream().noneMatch((var0x) -> var0x.getOriginalPokemon().getCurrentHealth() > 0)) {
                     cancel(var2, "参战精灵状态已改变，请重新发起对战。");
                     return;
                  }
               }
            }

            if (BattleRegistry.getBattleByParticipatingPlayer(var0) != null) {
               cancel(var2, "你已经在另一场对战中。");
            } else {
               PENDING.remove(var2.token());

               try {
                  PlayerModes.save(var0.getUUID(), var1.roco(), var1.remember());
                  var2.result().resolve(start(var2.format(), var2.a(), var2.b(), var2.checks(), var1.roco()));
               } catch (Exception var12) {
                  var2.result().resolve(error("模式选择失败，请查看服务端日志。"));
                  LoggerFactory.getLogger("rocomon").error("[Rocomon] 对战模式选择失败", var12);
               }

            }
         }
      }
   }

   public static void sweep() {
      for(Pending var1 : new ArrayList<>(PENDING.values())) {
         if (System.currentTimeMillis() > var1.deadline() || var1.player().hasDisconnected()) {
            cancel(var1, "模式选择已取消或超时。");
         }
      }

   }

   private static void cancel(Pending var0, String var1) {
      PENDING.remove(var0.token());
      var0.result().resolve(error(var1));
   }

   private static ErroredBattleStart error(String var0) {
      BattleStartError var1 = (var1x) -> Component.literal(var0);
      return new ErroredBattleStart(Set.of(var1), new BattleActorErrors());
   }

   private static record Pending(UUID token, ServerPlayer player, BattleFormat format, BattleSide a, BattleSide b, boolean checks, DeferredBattleStart result, long deadline) {
   }
}
