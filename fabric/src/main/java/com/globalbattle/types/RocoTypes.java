package com.globalbattle.types;

import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.api.types.ElementalTypes;
import com.cobblemon.mod.common.api.types.tera.TeraTypes;
import com.cobblemon.mod.common.api.types.tera.elemental.ElementalTypeTeraType;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RocoTypes {
   private static final Logger LOG = LoggerFactory.getLogger("globalbattle/roco-types");
   private static final String TINTS = "普通=#3F89B4 草=#4EBC73 火=#DF561E 水=#62A8FF 光=#4FC0FF 地=#987D44 冰=#63AEDA 龙=#E84A60 电=#E5CA00 毒=#BA62E0 虫=#9ECE21 武=#FF9531 翼=#3EC7CA 萌=#FF7CB1 幽=#9446EC 恶=#CF467A 机械=#24B9A3 幻=#4A3AD8";
   private static boolean registered = false;
   private static final Set<ResourceLocation> TERA_IDS = ConcurrentHashMap.newKeySet();

   public static boolean isRocoTera(ResourceLocation id) {
      return id != null && TERA_IDS.contains(id);
   }

   private RocoTypes() {
   }

   public static void registerAll() {
      if (!registered) {
         registered = true;
         int tera = 0;
         tera += reg("RocoNormal", "cobblemon.type.roconormal", 4164020, 18, 4164020, 2111042);
         tera += reg("RocoGrass", "cobblemon.type.rocograss", 5160051, 19, 5160051, 2310702);
         tera += reg("RocoFire", "cobblemon.type.rocofire", 14636574, 20, 14636574, 4334100);
         tera += reg("RocoWater", "cobblemon.type.rocowater", 6465791, 21, 6465791, 2240578);
         tera += reg("RocoLight", "cobblemon.type.rocolight", 5226751, 22, 5226751, 1979714);
         tera += reg("RocoGround", "cobblemon.type.rocoground", 9993540, 23, 9993540, 4340005);
         tera += reg("RocoIce", "cobblemon.type.rocoice", 6532826, 24, 6532826, 2439234);
         tera += reg("RocoDragon", "cobblemon.type.rocodragon", 15223392, 25, 15223392, 4333091);
         tera += reg("RocoElectric", "cobblemon.type.rocoelectric", 15059456, 26, 15059456, 4340749);
         tera += reg("RocoPoison", "cobblemon.type.rocopoison", 12215008, 27, 12215008, 3744834);
         tera += reg("RocoBug", "cobblemon.type.rocobug", 10407457, 28, 10407457, 3555862);
         tera += reg("RocoFight", "cobblemon.type.rocofight", 16749873, 29, 16749873, 4336663);
         tera += reg("RocoFly", "cobblemon.type.rocofly", 4114378, 30, 4114378, 1983042);
         tera += reg("RocoCute", "cobblemon.type.rococute", 16743601, 31, 16743601, 4335410);
         tera += reg("RocoGhost", "cobblemon.type.rocoghost", 9717484, 32, 9717484, 3087682);
         tera += reg("RocoDark", "cobblemon.type.rocodark", 13583994, 33, 13583994, 4333357);
         tera += reg("RocoMachine", "cobblemon.type.rocomachine", 2406819, 34, 2406819, 1589820);
         tera += reg("RocoMagic", "cobblemon.type.rocomagic", 4864728, 35, 4864728, 2038850);
         LOG.info("[Rocomon] 洛克 18 系：类型注册 18/18，太晶形态 {}/18，TeraTypes 表内现有 {} 条；技能格底色（hue 当 0xRRGGBB 用）=普通=#3F89B4 草=#4EBC73 火=#DF561E 水=#62A8FF 光=#4FC0FF 地=#987D44 冰=#63AEDA 龙=#E84A60 电=#E5CA00 毒=#BA62E0 虫=#9ECE21 武=#FF9531 翼=#3EC7CA 萌=#FF7CB1 幽=#9446EC 恶=#CF467A 机械=#24B9A3 幻=#4A3AD8（原生火是 #FF6E21，同一支格子底图乘出来的）", tera, countTera());
      }
   }

   private static int reg(String name, String langKey, int hue, int column, int primary, int secondary) {
      ElementalType type = ElementalTypes.register(name, Component.translatable(langKey), hue, column, primary, secondary);
      return putTera(type) ? 1 : 0;
   }

   private static boolean putTera(ElementalType type) {
      try {
         Field field = TeraTypes.class.getDeclaredField("types");
         field.setAccessible(true);
         HashMap<Object, Object> map = (HashMap)field.get(null);
         ElementalTypeTeraType tera = new ElementalTypeTeraType(type);
         TERA_IDS.add(tera.getId());
         map.put(tera.getId(), tera);
         return TeraTypes.forElementalType(type) == tera;
      } catch (Throwable e) {
         LOG.error("[Rocomon] 洛克系 {} 的太晶形态没登记上：{}", type.getName(), e.toString());
         return false;
      }
   }

   private static int countTera() {
      try {
         Field field = TeraTypes.class.getDeclaredField("types");
         field.setAccessible(true);
         return ((HashMap)field.get(null)).size();
      } catch (Throwable var1) {
         return -1;
      }
   }
}
