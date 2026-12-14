package com.globalbattle.mixin;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.battle.EnergySync;
import com.globalbattle.battle.RocoGateSync;
import com.globalbattle.battle.RocoLedgerSync;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(
   targets = {"com.cobblemon.mod.common.battles.ShowdownInterpreter"},
   remap = false
)
public abstract class ShowdownEnergyCaptureMixin {
   private static int globalbattle$captureLog;

   @ModifyVariable(
      method = {"interpretMessage$lambda$0(Lcom/cobblemon/mod/common/api/battles/model/PokemonBattle;Ljava/lang/String;)Lkotlin/Unit;"},
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0,
      remap = false,
      require = 0
   )
   private static String globalbattle$capture(String message, PokemonBattle battle) {
      RocoGateSync.sync(battle);
      String stripped = message;
      if (message != null && message.contains("|-rocoresponse|")) {
         var remaining = new java.util.ArrayList<String>();
         for (String line : message.split("\n", -1)) {
            if (!line.startsWith("|-rocoresponse|")) {
               remaining.add(line);
               continue;
            }
            if (!com.globalbattle.settings.ModePolicy.roco(battle.getFormat())) continue;
            String[] parts = line.stripTrailing().split("\\|", -1);
            if (parts.length != 4 || !parts[2].matches("[a-z0-9]{1,64}")) continue;
            String kind = switch (parts[3]) {
               case "attack" -> "攻击";
               case "defend" -> "防御";
               case "status" -> "状态";
               default -> null;
            };
            if (kind == null) continue;
            var text = net.minecraft.network.chat.Component.literal("【应对成功】")
               .append(net.minecraft.network.chat.Component.translatable("cobblemon.move." + parts[2]))
               .append("成功应对了对方的" + kind + "招式！")
               .withStyle(net.minecraft.ChatFormatting.GOLD);
            battle.dispatchGo(() -> {
               battle.broadcastChatMessage(text);
               return kotlin.Unit.INSTANCE;
            });
         }
         stripped = String.join("\n", remaining);
      }
      if(stripped!=null && stripped.contains("|debug|gbrocostat|")) {
         java.util.List<String> keep=new java.util.ArrayList<>();
         for(String line:stripped.split("\\n")) {
            if(line.contains("|debug|gbrocostat|")) com.globalbattle.battle.StageSync.observe(battle,line);
            else keep.add(line);
         }
         stripped=String.join("\n",keep);
      }
      stripped = com.globalbattle.battle.MarkSnapshotSync.capture(battle, stripped);
      stripped = EnergySync.capture(battle, stripped);
      stripped = RocoLedgerSync.capture(battle, stripped);
      if (stripped != message && globalbattle$captureLog < 3) {
         ++globalbattle$captureLog;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 能量接缝已挂上（第 {} 次截到机器行）", globalbattle$captureLog);
      }

      return stripped;
   }
}
