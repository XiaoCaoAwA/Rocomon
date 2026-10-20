package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.net.BattleFengxianS2CPayload;
import com.globalbattle.settings.BattleSystemAccess;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class RocoLedgerSync {
   private static final String TAG = "|-rocofx|";
   private static final int MAX_BATTLES = 8;
   private static final Map<UUID, Entry> BY_BATTLE = Collections.synchronizedMap(new LinkedHashMap<UUID, Entry>(4, 0.75F, false) {
      protected boolean removeEldestEntry(Map.Entry<UUID, RocoLedgerSync.Entry> var1) {
         return this.size() > 8;
      }
   });
   private static volatile String LAST_SIG = "";
   private static volatile UUID LAST_BATTLE;
   private static int logged;
   private static int swept;
   private static int emptied;

   private RocoLedgerSync() {
   }

   public static String capture(PokemonBattle var0, String var1) {
      if (var0 != null && var1 != null && var1.contains("|-rocofx|")) {
         try {
            ArrayList var2 = new ArrayList();
            int var3 = 0;

            for(String var7 : var1.split("\n")) {
               int var8 = var7.indexOf("|-rocofx|");
               if (var8 < 0) {
                  var2.add(var7);
               } else if (parseInto(var0, var7.substring(var8 + "|-rocofx|".length()))) {
                  ++var3;
               }
            }

            if (var3 == 0) {
               return var1;
            } else {
               return String.join("\n", var2);
            }
         } catch (Throwable var9) {
            GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 奉献账本行截获失败: {}", String.valueOf(var9));
            return var1;
         }
      } else {
         return var1;
      }
   }

   private static boolean parseInto(PokemonBattle var0, String var1) {
      RocoLedgerTable.Ledger var2 = RocoLedgerTable.parse(var1);
      if (var2 == null) {
         return false;
      } else {
         Entry var3 = (Entry)BY_BATTLE.computeIfAbsent(var0.getBattleId(), (var1x) -> new Entry(var0));
         synchronized(var3.sides) {
            if (var2.points() <= 0) {
               var3.sides.remove(var2.side());
            } else {
               var3.sides.put(var2.side(), var2);
            }
         }

         push(var0, var3);
         return true;
      }
   }

   private static void push(PokemonBattle var0, Entry var1) {
      if (!BattleSystemAccess.enabled(var0)) {
         pushEmptyOnce(var0);
      } else {
         String var2 = RocoLedgerTable.signature(ledgers(var1));
         UUID var3 = var0.getBattleId();
         if (RocoLedgerTable.shouldSend(LAST_SIG, LAST_BATTLE, var2, var3)) {
            LAST_SIG = var2;
            LAST_BATTLE = var3;
            send(var0, var2, snapshot(var1));
         }
      }
   }

   private static List<RocoLedgerTable.Ledger> ledgers(Entry var0) {
      synchronized(var0.sides) {
         return new ArrayList(var0.sides.values());
      }
   }

   private static List<BattleFengxianS2CPayload.RocoLedger> snapshot(Entry var0) {
      synchronized(var0.sides) {
         ArrayList var2 = new ArrayList(var0.sides.size());

         for(RocoLedgerTable.Ledger var4 : var0.sides.values()) {
            var2.add(new BattleFengxianS2CPayload.RocoLedger(var4.side(), var4.points(), var4.max()));
         }

         return var2;
      }
   }

   private static void send(PokemonBattle var0, String var1, List<BattleFengxianS2CPayload.RocoLedger> var2) {
      BattleFengxianS2CPayload var3 = new BattleFengxianS2CPayload(var2);
      int var4 = 0;

      for(ServerPlayer var6 : playersOf(var0)) {
         if (var6 != null) {
            try {
               ServerPlayNetworking.send(var6, var3);
               ++var4;
            } catch (RuntimeException var8) {
            }
         }
      }

      if (logged < 6) {
         ++logged;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 奉献账本同步 阵营={} 签名=[{}] 收包玩家={} 个", new Object[]{var2.size(), var1, var4});
      }

   }

   private static void pushEmptyOnce(PokemonBattle var0) {
      if (emptied < 1) {
         ++emptied;
         int var1 = sendRaw(var0, new BattleFengxianS2CPayload(List.of()));
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克玩法闸=关 奉献账本清空并停发 收包玩家={} 个", var1);
      }
   }

   private static int sendRaw(PokemonBattle var0, BattleFengxianS2CPayload var1) {
      int var2 = 0;

      for(ServerPlayer var4 : playersOf(var0)) {
         if (var4 != null) {
            try {
               ServerPlayNetworking.send(var4, var1);
               ++var2;
            } catch (RuntimeException var6) {
            }
         }
      }

      return var2;
   }

   public static void sweepEnded() {
      ArrayList var0 = new ArrayList();
      ArrayList<PokemonBattle> var1 = new ArrayList<>();
      synchronized(BY_BATTLE) {
         Iterator var3 = BY_BATTLE.entrySet().iterator();

         while(var3.hasNext()) {
            Map.Entry var4 = (Map.Entry)var3.next();
            Entry var5 = (Entry)var4.getValue();

            boolean var6;
            try {
               boolean var7 = var5.battle == null || var5.battle.getEnded();
               boolean var8 = var5.battle != null && BattleRegistry.getBattle((UUID)var4.getKey()) != null;
               var6 = RocoLedgerTable.shouldDrop(var7, var8);
            } catch (RuntimeException var11) {
               var6 = true;
            }

            if (var6) {
               if (!var5.sides.isEmpty()) {
                  var1.add(var5.battle);
               }

               var3.remove();
               var0.add((UUID)var4.getKey());
            }
         }
      }

      for(PokemonBattle var13 : var1) {
         if (var13 != null) {
            try {
               sendRaw(var13, new BattleFengxianS2CPayload(List.of()));
            } catch (RuntimeException var10) {
            }
         }
      }

      if (!var0.isEmpty() && swept < 6) {
         ++swept;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 战斗结束清奉献账 战斗={} 清显示包={} 个", var0.size(), var1.size());
      }

   }

   private static Iterable<ServerPlayer> playersOf(PokemonBattle var0) {
      try {
         List var1 = var0.getPlayers();
         return var1 == null ? List.of() : var1;
      } catch (RuntimeException var2) {
         return List.of();
      }
   }

   public static boolean holds(UUID var0) {
      return var0 != null && BY_BATTLE.containsKey(var0);
   }

   private static final class Entry {
      final PokemonBattle battle;
      final Map<String, RocoLedgerTable.Ledger> sides = new LinkedHashMap();

      Entry(PokemonBattle var1) {
         this.battle = var1;
      }
   }
}
