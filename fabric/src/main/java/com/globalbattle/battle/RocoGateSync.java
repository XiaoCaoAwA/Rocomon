package com.globalbattle.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.config.ModeEffectsConfig;
import com.globalbattle.settings.ModePolicy;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.UUID;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

public final class RocoGateSync {
   private static final TagKey<Biome>[] GRASS_TAGS;
   // Only the embedded engine has a receiver for live control messages.
   private static final Map<PokemonBattle, Integer> SEEN = Collections.synchronizedMap(new WeakHashMap<>());

   private RocoGateSync() {}

   private static int flags(PokemonBattle battle) {
      return (ModePolicy.roco(battle.getFormat()) ? 1 : 0)
         | (night(battle) ? 2 : 0) | (grassland(battle) ? 4 : 0);
   }

   private static JsonObject environment(int flags) {
      JsonObject data = new JsonObject();
      data.addProperty("enabled", (flags & 1) != 0);
      data.addProperty("night", (flags & 2) != 0);
      data.addProperty("grass", (flags & 4) != 0);
      return data;
   }

   public static String[] bootstrap(PokemonBattle battle, String[] messages, boolean embedded) {
      for (int i = 0; i < messages.length; i++) {
         String[] lines = messages[i].split("\n", -1);
         for (int k = 0; k < lines.length; k++) {
            if (!lines[k].startsWith(">start ")) continue;
            JsonObject start = JsonParser.parseString(lines[k].substring(7)).getAsJsonObject();
            int flags = flags(battle);
            JsonObject data = environment(flags);
            data.add("effects", JsonParser.parseString(ModeEffectsConfig.snapshot(battle, (flags & 1) != 0)));
            if (embedded) {
               start.add("rocomon", data);
               SEEN.put(battle, flags);
            } else if (start.has("format") && start.get("format").isJsonObject()) {
               start.getAsJsonObject("format").add("rocomon", data);
            }
            lines[k] = ">start " + start;
            String[] out = messages.clone();
            out[i] = String.join("\n", lines);
            return out;
         }
      }
      GlobalBattleCoreMod.LOGGER.warn("[Rocomon] Missing Showdown start message, leaving stream unchanged");
      return messages;
   }

   public static void sync(PokemonBattle battle) {
      if (!supportsControl(battle)) return;
      Integer previous = SEEN.get(battle);
      if (previous == null) return;
      int current = flags(battle);
      if (previous == current) return;
      JsonObject data = environment(current);
      data.addProperty("kind", "environment");
      SEEN.put(battle, current);
      battle.writeShowdownAction(">rocomon " + data);
   }

   public static boolean supportsWish(PokemonBattle battle) {
      return supportsControl(battle);
   }

   public static void echo(PokemonBattle battle, UUID id, int turn, String move, boolean dark) {
      if (!supportsControl(battle)) return;
      JsonObject data = new JsonObject();
      data.addProperty("kind", "echo");
      data.addProperty("move", move);
      data.addProperty("uuid", id.toString());
      data.addProperty("turn", turn);
      data.addProperty("dark", dark);
      battle.writeShowdownAction(">rocomon " + data);
   }

   public static boolean supportsControl(PokemonBattle battle) {
      // Pending interpreter callbacks can run after end() has disposed of the Showdown stream.
      if (battle == null) return false;
      if (battle.getEnded() || BattleRegistry.getBattle(battle.getBattleId()) != battle) {
         SEEN.remove(battle);
         return false;
      }
      return SEEN.containsKey(battle);
   }

   public static void wish(PokemonBattle battle, UUID id, String type, int turn) {
      if (!supportsWish(battle)) return;
      JsonObject data = new JsonObject();
      data.addProperty("kind", "wish");
      data.addProperty("uuid", id.toString());
      data.addProperty("type", type);
      data.addProperty("turn", turn);
      battle.writeShowdownAction(">rocomon " + data);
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
   }
}


