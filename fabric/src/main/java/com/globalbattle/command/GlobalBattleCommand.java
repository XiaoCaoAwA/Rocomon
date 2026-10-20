package com.globalbattle.command;

import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.api.BattleMemory;
import com.globalbattle.api.GlobalBattleApi;
import com.globalbattle.api.MoveUsageRecord;
import com.globalbattle.api.PokemonMemory;
import com.globalbattle.api.SideMemory;
import com.globalbattle.api.TurnRecord;
import com.globalbattle.battle.BattleMemoryRegistry;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class GlobalBattleCommand {
   private GlobalBattleCommand() {
   }

   public static void register() {
      CommandRegistrationCallback.EVENT.register((CommandRegistrationCallback)(dispatcher, registryAccess, environment) -> dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("globalbattle").requires((src) -> src.hasPermission(2))).then(Commands.literal("status").executes(GlobalBattleCommand::status))).then(Commands.literal("reload").executes(GlobalBattleCommand::reload))).then(((LiteralArgumentBuilder)Commands.literal("battle").executes((ctx) -> battle(ctx, (ServerPlayer)null))).then(Commands.argument("player", EntityArgument.player()).executes((ctx) -> battle(ctx, EntityArgument.getPlayer(ctx, "player")))))).then(Commands.literal("dump").then(Commands.argument("battleId", UuidArgument.uuid()).executes(GlobalBattleCommand::dump)))));
   }

   private static int status(CommandContext<CommandSourceStack> ctx) {
      int live = GlobalBattleApi.liveBattleCount();
      StringBuilder sb = new StringBuilder();
      sb.append("§a[全局战斗] §f当前记录中的战斗数: §e").append(live);
      if (live > 0) {
         for(BattleMemory m : GlobalBattleApi.allLiveBattles()) {
            sb.append("\n§7  - ").append(m.battleId).append(" 回合=").append(m.turns.size()).append(" 记忆规则命中=").append(m.matchedRules.size()).append(" 禁技次数=").append(m.bannedMoveHits.values().stream().mapToInt(Integer::intValue).sum());
         }
      }

      send(ctx, sb.toString());
      return 1;
   }

   private static int reload(CommandContext<CommandSourceStack> ctx) {
      GlobalBattleCoreMod.reloadConfig();
      send(ctx, "§a[全局战斗] §f配置已重载: " + GlobalBattleCoreMod.config().toString().length() + "B");
      return 1;
   }

   private static int battle(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
      CommandSourceStack src = (CommandSourceStack)ctx.getSource();
      List<BattleMemoryRegistry.Entry> candidates = new ArrayList();

      for(BattleMemoryRegistry.Entry e : BattleMemoryRegistry.allLive()) {
         if (target == null) {
            candidates.add(e);
         } else {
            try {
               UUID uid = target.getUUID();

               for(UUID pu : e.battle.getPlayerUUIDs()) {
                  if (pu.equals(uid)) {
                     candidates.add(e);
                     break;
                  }
               }
            } catch (Exception var17) {
            }
         }
      }

      if (candidates.isEmpty()) {
         String var10001 = target == null ? "没有" : target.getName().getString() + " 没有";
         send(ctx, var10001 + "正在记录的战斗。");
         return 0;
      } else {
         StringBuilder sb = new StringBuilder();
         int shown = 0;

         for(BattleMemoryRegistry.Entry ex : candidates) {
            BattleMemory m = ex.memory;
            sb.append("\n§a战斗 §f").append(m.battleId).append(" §7(类型 ").append(m.battleTypeLabel).append(", ").append(m.turns.size()).append(" 回合, 规则命中 ").append(m.matchedRules.size()).append(" 条)");

            for(SideMemory side : m.sides.values()) {
               sb.append("\n  §e[").append(side.sideId).append(side.hasPlayer ? "·玩家" : "").append("]§r");

               for(PokemonMemory pm : side.pokemon.values()) {
                  sb.append("\n    §f").append(pm.pnx);
                  if (pm.speciesId != null) {
                     sb.append(" §7").append(pm.speciesId);
                  }

                  int cur = ex.battle.getTurn();
                  String lastT = cur > 1 ? pm.lastTypeUsedBefore(cur) : pm.lastMoveTypeUsed();
                  sb.append(" §r上回合技能属性: §b").append(lastT == null ? "-" : lastT);
                  MoveUsageRecord lm = pm.lastMoveUsedBefore(cur > 1 ? cur : Integer.MAX_VALUE);
                  if (lm != null) {
                     sb.append(" §7(").append(lm.moveName).append(")");
                  }

                  String recv = cur > 1 ? pm.lastReceivedTypeBefore(cur) : pm.lastReceivedType();
                  sb.append(" §r上回合被打属性: §b").append(recv == null ? "-" : recv);
               }
            }

            int from = Math.max(0, m.turns.size() - 3);

            for(int i = from; i < m.turns.size(); ++i) {
               TurnRecord tr = (TurnRecord)m.turns.get(i);
               sb.append("\n  §7回合#").append(tr.turnNumber).append(":");

               for(MoveUsageRecord r : tr.byPokemon.values()) {
                  sb.append("\n    §7  - ").append(r.summarize());
               }
            }

            ++shown;
            if (shown >= 3) {
               break;
            }
         }

         send(ctx, sb.toString());
         return 1;
      }
   }

   private static int dump(CommandContext<CommandSourceStack> ctx) {
      UUID id = UuidArgument.getUuid(ctx, "battleId");
      Optional<BattleMemory> om = GlobalBattleApi.battle(id);
      if (om.isEmpty()) {
         send(ctx, "§c没有找到该战斗的记忆: " + String.valueOf(id));
         return 0;
      } else {
         BattleMemory m = (BattleMemory)om.get();
         StringBuilder sb = new StringBuilder(m.summarize());
         sb.append("\n§e规则命中: ");
         if (m.matchedRules.isEmpty()) {
            sb.append("无");
         } else {
            for(String s : m.matchedRules) {
               sb.append(" ").append(s);
            }
         }

         sb.append("\n§e禁用技能命中: ");
         if (m.bannedMoveHits.isEmpty()) {
            sb.append("无");
         } else {
            m.bannedMoveHits.forEach((k, v) -> sb.append(" ").append(k).append("×").append(v));
         }

         sb.append("\n§e挂账倍率: ");
         if (m.pendingDamageMultipliers.isEmpty()) {
            sb.append("无");
         } else {
            m.pendingDamageMultipliers.forEach((k, v) -> sb.append(" ").append(k).append("→").append(v));
         }

         send(ctx, sb.toString());
         return 1;
      }
   }

   private static void send(CommandContext<CommandSourceStack> ctx, String text) {
      try {
         ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal(text), false);
      } catch (Exception var3) {
         ((CommandSourceStack)ctx.getSource()).sendFailure(Component.literal("§c[全局战斗] 输出失败: " + String.valueOf(var3)));
      }

   }
}
