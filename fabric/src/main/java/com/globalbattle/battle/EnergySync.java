package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.ShowdownInterpreter;
import com.cobblemon.mod.common.battles.dispatch.InstructionSet;
import com.cobblemon.mod.common.battles.interpreter.instructions.MoveInstruction;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.net.BattleEnergyS2CPayload;
import com.globalbattle.net.BattleEnergyS2CPayload.SlotEnergy;
import com.globalbattle.net.Echo;
import com.globalbattle.settings.BattleSystemAccess;
import com.globalbattle.settings.ModePolicy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicLong;
import kotlin.Unit;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class EnergySync {
   private static final String TAG = "|-rocoenergy|";
   private static final int MAX_BATTLES = 8;
   private static final Map<UUID, Map<String, SlotEnergy>> BY_BATTLE = Collections.synchronizedMap(
      new LinkedHashMap<UUID, Map<String, SlotEnergy>>(4, 0.75F, true) {
         @Override protected boolean removeEldestEntry(Map.Entry<UUID, Map<String, SlotEnergy>> entry) {
            return size() > MAX_BATTLES;
         }
      });

   // Never put the move list, mode choice or Pokemon UUID into the replay.
   // Each token belongs to just one battle and is consumed at parse time.
   private record Snapshot(SlotEnergy row, String[] fields, boolean beforeMove) {}
   private static final AtomicLong NEXT = new AtomicLong();
   private static final Map<PokemonBattle, Map<String, Snapshot>> PENDING = new WeakHashMap<>();

   private EnergySync() {}

   public static void init() {
      ShowdownInterpreter.registerUpdateInstructionParser("-rocoenergy", (battle, set, message, rest) -> {
         Snapshot event = take(battle, message.getRawMessage());
         if (event == null) return current -> {};
         // During parsing this list contains ONLY preceding instructions. The next
         // MoveInstruction itself waits for the same previous animation to finish.
         MoveInstruction previous = event.beforeMove() ? priorMove(set) : null;
         return current -> {
            if (current != battle || current.getEnded() || !ModePolicy.roco(current.getFormat())) return;
            // Read the future during playback. It is not populated at parse time.
            if (previous != null) current.dispatchFuture(previous::getFuture);
            current.dispatchGo(() -> {
               if (!current.getEnded() && ModePolicy.roco(current.getFormat())) {
                  try {
                     apply(current, event);
                  } catch (RuntimeException ignored) {
                     GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 能量同步失败，继续处理战斗消息。");
                  }
               }
               return Unit.INSTANCE;
            });
         };
      });
   }

   private static MoveInstruction priorMove(InstructionSet set) {
      var instructions = set.getInstructions();
      for (int i = instructions.size() - 1; i >= 0; --i)
         if (instructions.get(i) instanceof MoveInstruction move) return move;
      return null;
   }

   private static Snapshot take(PokemonBattle battle, String token) {
      synchronized (PENDING) {
         var events = PENDING.get(battle);
         if (events == null) return null;
         Snapshot event = events.remove(token);
         if (events.isEmpty()) PENDING.remove(battle);
         return event;
      }
   }

   public static String capture(PokemonBattle battle, String message) {
      if (message == null || !message.contains(TAG)) return message;
      boolean enabled = battle != null && !battle.getEnded() && ModePolicy.roco(battle.getFormat())
            && message.startsWith("update\n");
      var lines = message.split("\n", -1);
      var keep = new ArrayList<String>();
      var events = new HashMap<String, Snapshot>();
      for (int i = 0; i < lines.length; ++i) {
         String line = lines[i];
         if (!line.contains(TAG)) {
            keep.add(line);
         } else if (enabled && line.startsWith(TAG)) {
            try {
               Snapshot event = parse(line.substring(TAG.length()).stripTrailing(), followingAction(lines, i));
               if (event == null) continue;
               String token = TAG + NEXT.incrementAndGet();
               events.put(token, event);
               keep.add(token);
            } catch (IllegalArgumentException ignored) {
               // A malformed private record must not reach the replay or discard other actions.
            }
         }
      }
      if (!events.isEmpty()) synchronized (PENDING) {
         PENDING.put(battle, events);
      }
      return String.join("\n", keep);
   }

   // A response can change another skill's cost immediately after payment.
   // Both updates must wait for the previous move, without delaying an earlier
   // recovery. Only skip consecutive rows with the same owner AND energy.
   static String followingAction(String[] lines, int i) {
      String first = lines[i];
      int end = TAG.length() - 1;
      for (int k = 0; k < 4; ++k) {
         end = first.indexOf('|', end + 1);
         if (end < 0) return i + 1 < lines.length ? lines[i + 1] : "";
      }
      String prefix = first.substring(0, end + 1);
      for (int j = i + 1; j < lines.length; ++j) {
         if (!lines[j].startsWith(prefix)) return lines[j];
      }
      return "";
   }

   private static Snapshot parse(String line, String next) {
      String[] f = line.split("\\|", -1);
      if (f.length != 4 && f.length != 5 && f.length != 8) return null;
      String slot = f[0].split(":", 2)[0].trim();
      if (!slot.matches("p[1-4][a-f]")) return null;
      int energy = Integer.parseInt(f[1]), max = Integer.parseInt(f[2]), pending = Integer.parseInt(f[3]);
      if (energy < 0 || max <= 0 || pending < 0) return null;
      var ids = new ArrayList<String>();
      var costs = new ArrayList<Integer>();
      if (f.length >= 5 && !f[4].isEmpty()) {
         for (String pair : f[4].split(",", -1)) {
            int sep = pair.indexOf(':');
            if (sep < 1 || ids.size() >= 12) return null;
            String id = pair.substring(0, sep);
            int cost = Integer.parseInt(pair.substring(sep + 1));
            if (!id.matches("[a-z0-9]{1,64}") || cost < 0) return null;
            ids.add(id);
            costs.add(cost);
         }
      }
      var row = new SlotEnergy(slot, energy, max, pending, List.copyOf(ids), List.copyOf(costs));
      return new Snapshot(row, f, next.startsWith("|move|" + slot + ":") || next.startsWith("|move|" + slot + "|"));
   }

   // Only a played instruction can advance the table. Otherwise the first
   // attack would already include the second attack's debit or a later heal.
   private static void apply(PokemonBattle battle, Snapshot event) {
      var row = event.row();
      boolean changed;
      synchronized (BY_BATTLE) {
         var current = BY_BATTLE.computeIfAbsent(battle.getBattleId(), key -> new LinkedHashMap<>());
         changed = !row.equals(current.put(row.slot(), row));
      }
      if (battle.getPlayers().isEmpty()) return;
      // Choices can change even when costs match. Echo verifies the owner and turn.
      if (event.fields().length == 8) {
         for (String move : Echo.MOVES) {
            int index = row.moveIds().indexOf(move);
            if (index >= 0) Echo.sync(battle, event.fields(), move, row.costs().get(index));
         }
      }
      if (!changed) return;
      boolean enabled = BattleSystemAccess.enabled(battle);
      var rows = visibleRows(battle);
      for (var player : battle.getPlayers()) {
         if (player == null) continue;
         try {
            ServerPlayNetworking.send(player, enabled ? MoveDetailsSync.visibleEnergy(battle, player, rows)
                  : new BattleEnergyS2CPayload(List.of()));
         } catch (RuntimeException ignored) {
            // A disconnected recipient must not prevent delivery to other players.
         }
      }
   }

   static List<SlotEnergy> visibleRows(PokemonBattle battle) {
      synchronized (BY_BATTLE) {
         var rows = BY_BATTLE.get(battle.getBattleId());
         return rows == null ? List.of() : List.copyOf(rows.values());
      }
   }
}
