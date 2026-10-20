package com.globalbattle.ban;

import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.util.Ids;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class RocoBanlist {
   public static final String RESOURCE = "/data/rocomon/roco_banlist.json";
   private static final RocoBanlist INSTANCE = read();
   private final boolean loaded;
   private final Set<String> moves;
   private final Set<String> abilities;
   private final Set<String> items;

   private RocoBanlist(boolean loaded, Set<String> moves, Set<String> abilities, Set<String> items) {
      this.loaded = loaded;
      this.moves = moves;
      this.abilities = abilities;
      this.items = items;
   }

   public static RocoBanlist current() {
      return INSTANCE;
   }

   public boolean loaded() {
      return this.loaded;
   }

   public boolean bannedMove(String shownName) {
      return this.moves.contains(Ids.toId(shownName));
   }

   public boolean bannedAbility(String shownName) {
      return this.abilities.contains(Ids.toId(shownName));
   }

   public boolean bannedItem(String itemId) {
      return this.items.contains(Ids.toId(itemId));
   }

   public int moveCount() {
      return this.moves.size();
   }

   public int abilityCount() {
      return this.abilities.size();
   }

   public int itemCount() {
      return this.items.size();
   }

   private static RocoBanlist read() {
      try {
         InputStream in = RocoBanlist.class.getResourceAsStream("/data/rocomon/roco_banlist.json");

         RocoBanlist var9;
         label48: {
            RocoBanlist var5;
            try {
               if (in == null) {
                  GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 洛克禁带名单没找到（{}），闸门与野生改写一律放行。", "/data/rocomon/roco_banlist.json");
                  var9 = new RocoBanlist(false, Set.of(), Set.of(), Set.of());
                  break label48;
               }

               JsonElement root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
               Set<String> m = ids(root.getAsJsonObject().getAsJsonArray("moves"));
               Set<String> a = ids(root.getAsJsonObject().getAsJsonArray("abilities"));
               Set<String> i = ids(root.getAsJsonObject().getAsJsonArray("items"));
               GlobalBattleCoreMod.LOGGER.info("[Rocomon] 洛克禁带名单已载入 招式={} 特性={} 道具={}", new Object[]{m.size(), a.size(), i.size()});
               var5 = new RocoBanlist(true, m, a, i);
            } catch (Throwable var7) {
               if (in != null) {
                  try {
                     in.close();
                  } catch (Throwable var6) {
                     var7.addSuppressed(var6);
                  }
               }

               throw var7;
            }

            if (in != null) {
               in.close();
            }

            return var5;
         }

         if (in != null) {
            in.close();
         }

         return var9;
      } catch (Throwable t) {
         GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 洛克禁带名单读失败（{}），闸门一律放行。原因: {}", "/data/rocomon/roco_banlist.json", String.valueOf(t));
         return new RocoBanlist(false, Set.of(), Set.of(), Set.of());
      }
   }

   private static Set<String> ids(JsonArray arr) {
      if (arr == null) {
         return Collections.emptySet();
      } else {
         Set<String> out = new HashSet();

         for(JsonElement e : arr) {
            if (e != null && e.isJsonObject()) {
               JsonObject o = e.getAsJsonObject();
               if (o.has("id") && o.get("id").isJsonPrimitive()) {
                  String id = Ids.toId(o.get("id").getAsString());
                  if (!id.isEmpty()) {
                     out.add(id);
                  }
               }
            }
         }

         return Set.copyOf(out);
      }
   }
}
