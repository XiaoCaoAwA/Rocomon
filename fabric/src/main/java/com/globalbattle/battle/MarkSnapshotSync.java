package com.globalbattle.battle;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.ShowdownInterpreter;
import com.globalbattle.marks.MarkCatalog;
import com.globalbattle.net.*;
import com.globalbattle.net.BattleMarksS2CPayload.SideMarks;
import com.globalbattle.settings.ModePolicy;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import kotlin.Unit;
public final class MarkSnapshotSync {
 private static final Map<PokemonBattle,Map<String,List<BattleMarksS2CPayload.Mark>>> states=Collections.synchronizedMap(new WeakHashMap<>());
 private static final String TAG = "|-rocomarks|";
 private static final AtomicLong NEXT = new AtomicLong();
 private static final Map<PokemonBattle, Map<String, List<SideMarks>>> pending = new WeakHashMap<>();

 static void init() {
  ShowdownInterpreter.registerUpdateInstructionParser("-rocomarks", (battle, set, message, rest) -> {
   var rows = take(battle, message.getRawMessage());
   return current -> {
    if (rows == null || current != battle || current.getEnded() || !ModePolicy.roco(current.getFormat())) return;
    current.dispatchGo(() -> {
     if (!current.getEnded() && ModePolicy.roco(current.getFormat())) {
      try {
       apply(current, rows);
      } catch (RuntimeException ignored) {
       com.globalbattle.GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 印记同步失败，继续处理战斗消息。");
      }
     }
     return Unit.INSTANCE;
    });
   };
  });
 }

 private static List<SideMarks> take(PokemonBattle battle, String token) {
  synchronized (pending) {
   var events = pending.get(battle);
   if (events == null) return null;
   var rows = events.remove(token);
   if (events.isEmpty()) pending.remove(battle);
   return rows;
  }
 }
 public static boolean active(PokemonBattle battle){return states.containsKey(battle);}
 public static boolean hasSleep(PokemonBattle battle, com.cobblemon.mod.common.pokemon.Pokemon target) {
  for (var actor : battle.getActors()) for (var active : actor.getActivePokemon()) {
   var mon = active.getBattlePokemon();
   if (mon == null || !(mon.getUuid().equals(target.getUuid())
       || mon.getOriginalPokemon() == target || mon.getEffectedPokemon() == target)) continue;
   String side = actor.getShowdownId();
   String slot = active.getPNX();
   synchronized (states) {
    var bySlot = states.get(battle);
    if (bySlot != null) {
     return bySlot.getOrDefault(slot, List.of()).stream().anyMatch(mark -> "sleepmark".equals(mark.id()))
         || bySlot.getOrDefault(side, List.of()).stream().anyMatch(mark -> "sleepmark".equals(mark.id()));
    }
   }
   return BattleMemoryRegistry.get(battle.getBattleId()).map(memory -> memory.side(side))
       .map(row -> row.marks.containsKey("sleepmark")).orElse(false);
  }
  return false;
 }
 public static List<BattleMarksS2CPayload.Mark> parse(String encoded){
  List<BattleMarksS2CPayload.Mark> marks=new ArrayList<>();
  if(encoded.isEmpty())return List.of();
  for(String part:encoded.split(",")){
   String[] fields=part.split(":",-1);if(fields.length!=3||!fields[0].matches("[a-z0-9]+"))throw new IllegalArgumentException("Invalid mark entry");
   int stacks=Integer.parseInt(fields[1]),polarity=Integer.parseInt(fields[2]);
   if(stacks<1||stacks>9999||polarity<0||polarity>2)throw new IllegalArgumentException("Invalid mark values");
   if(!MarkCatalog.includeInSnapshot(fields[0],stacks))continue;
   marks.add(new BattleMarksS2CPayload.Mark(fields[0],stacks,polarity));if(marks.size()>32)throw new IllegalArgumentException("Too many marks");
  }return List.copyOf(marks);
 }
 public static String capture(PokemonBattle battle, String message) {
  if (message == null || !message.contains(TAG)) return message;
  boolean roco = battle != null && ModePolicy.roco(battle.getFormat());
  boolean enabled = battle != null && (!roco || !battle.getEnded() && message.startsWith("update\n"));
  var keep = new ArrayList<String>();
  var events = new HashMap<String, List<SideMarks>>();
  var rows = new ArrayList<SideMarks>();
  for (String line : message.split("\n", -1)) {
   int offset = line.indexOf(TAG);
   if (offset < 0) {
    if (roco) flush(rows, keep, events);
    keep.add(line);
   } else if (enabled && (!roco || offset == 0)) {
    try {
     String[] fields = line.substring(offset + TAG.length()).stripTrailing().split("\\|", -1);
     if (fields.length == 2 && fields[0].matches("p[1-4][a-c]?"))
      rows.add(new SideMarks(fields[0], parse(fields[1])));
    } catch (IllegalArgumentException ignored) {
     // Neither malformed rows nor their private contents belong in a replay.
    }
   }
  }
  if (roco) {
   flush(rows, keep, events);
   if (!events.isEmpty()) {
    // Suppress the legacy MarksSync fallback without publishing future chips.
    states.computeIfAbsent(battle, b -> new LinkedHashMap<>());
    synchronized (pending) { pending.put(battle, events); }
   }
  } else if (!rows.isEmpty()) {
   apply(battle, rows);
  }
  return String.join("\n", keep);
 }

 // Adjacent side/slot rows are one HUD update (e.g. freeze stacks and their
 // threshold). Never merge across an intervening move, hit or faint.
 private static void flush(List<SideMarks> rows, List<String> keep, Map<String, List<SideMarks>> events) {
  if (rows.isEmpty()) return;
  String token = TAG + NEXT.incrementAndGet();
  events.put(token, List.copyOf(rows));
  keep.add(token);
  rows.clear();
 }

 private static void apply(PokemonBattle battle, List<SideMarks> rows) {
  synchronized (states) {
   var bySide = states.computeIfAbsent(battle, b -> new LinkedHashMap<>());
   for (var row : rows) {
    if (row.sideId().length() == 3 && row.marks().isEmpty()) bySide.remove(row.sideId());
    else bySide.put(row.sideId(), row.marks());
   }
  }
  if (battle.getPlayers().isEmpty()) return;
  BattleNetworking.sendToBattle(battle, new BattleMarksS2CPayload(battle.getBattleId(), visibleRows(battle)));
 }

 static List<SideMarks> visibleRows(PokemonBattle battle) {
  synchronized (states) {
   var bySide = states.get(battle);
   if (bySide == null) return List.of();
   var rows = new ArrayList<SideMarks>();
   bySide.forEach((id, marks) -> rows.add(new SideMarks(id, marks)));
   return List.copyOf(rows);
  }
 }
}
