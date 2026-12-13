package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.pokedex.PokedexEntryProgress;
import com.cobblemon.mod.common.api.pokemon.stats.Stat;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.client.battle.ActiveClientBattlePokemon;
import com.cobblemon.mod.common.client.battle.ClientBattle;
import com.cobblemon.mod.common.client.battle.ClientBattleActor;
import com.cobblemon.mod.common.client.battle.ClientBattlePokemon;
import com.cobblemon.mod.common.client.battle.ClientBattleSide;
import com.cobblemon.mod.common.client.battle.SingleActionRequest;
import com.cobblemon.mod.common.client.gui.battle.BattleOverlay;
import com.cobblemon.mod.common.pokemon.Species;
import com.cobblemon.mod.common.pokemon.status.PersistentStatus;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.client.BattleMarksClientState;
import com.globalbattle.client.EnergyClientState;
import com.globalbattle.client.EnergyUiRenderer;
import com.globalbattle.client.FieldClientState;
import com.globalbattle.client.FreezeBarRenderer;
import com.globalbattle.client.MarkChipRenderer;
import com.globalbattle.client.MarkHover;
import com.globalbattle.client.RocoLedgerClientState;
import com.globalbattle.client.StatStageSource;
import com.globalbattle.marks.MarkCatalog;
import com.globalbattle.rules.SystemSwitches;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({BattleOverlay.class})
public abstract class BattleOverlayMarksMixin {
   private static boolean globalbattle$renderFailed;
   private static int globalbattle$geometryLogs;
   private static final Map<String, Integer> globalbattle$emptyLog = new ConcurrentHashMap();
   private static final Map<String, Integer> globalbattle$freezeLog = new ConcurrentHashMap();
   private static ClientBattle globalbattle$rowCapBattle;
   private static final Map<String, Integer> globalbattle$rowCapSeen = new ConcurrentHashMap();
   private static int globalbattle$statRowLog;
   private static int globalbattle$fieldLog;
   private static final Map<Boolean, Map<String, Integer>> globalbattle$lastStatLog = new ConcurrentHashMap();
   private static int globalbattle$hoverProbe;
   private static int globalbattle$mirrorProbe;
   private static ClientBattle globalbattle$mirrorBattle;
   private static final List<MarkHover.Chip> globalbattle$chips = MarkHover.chips();
   private static ClientBattle globalbattle$lastBattle;
   private static int globalbattle$battleSwaps;

   private static String globalbattle$listText(List<BattleMarksClientState.View> row) {
      if (row.isEmpty()) {
         return "空";
      } else {
         StringBuilder sb = new StringBuilder();

         for(BattleMarksClientState.View v : row) {
            if (sb.length() > 0) {
               sb.append(',');
            }

            sb.append(v.id()).append(':').append(v.stacks());
         }

         return sb.toString();
      }
   }

   private static void logGeometryOnce(String sideId, boolean leftSide, int index, boolean compact, int actorsPerSide, float x, int y, int w, int h) {
      if (globalbattle$geometryLogs < 4) {
         ++globalbattle$geometryLogs;
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 印记行几何 side={} leftSide={} index={} compact={} actorsPerSide={} tile=({},{}) size={}x{} scaledWidth={}", new Object[]{sideId, leftSide, index, compact, actorsPerSide, x, y, w, h, Minecraft.getInstance().getWindow().getGuiScaledWidth()});
      }
   }

   private static void globalbattle$dumpMirror(ClientBattle battle, String fromSide) {
      if (battle != globalbattle$mirrorBattle) {
         globalbattle$mirrorBattle = battle;
         globalbattle$mirrorProbe = 0;
      }

      if (globalbattle$mirrorProbe < 3) {
         ++globalbattle$mirrorProbe;

         try {
            StringBuilder sb = new StringBuilder();
            ClientBattleSide[] sides = new ClientBattleSide[]{battle.getSide1(), battle.getSide2()};

            for(int i = 0; i < sides.length; ++i) {
               ClientBattleSide s = sides[i];
               sb.append(" side").append(i + 1).append("=null");
               if (s != null) {
                  List<ClientBattleActor> actors = s.getActors();
                  sb.setLength(sb.length() - 5);
                  sb.append(" side").append(i + 1).append("{actor=").append(actors == null ? -1 : actors.size());
                  if (actors != null) {
                     for(ClientBattleActor a : actors) {
                        List<ActiveClientBattlePokemon> act = a.getActivePokemon();
                        StringBuilder pnx = new StringBuilder();
                        if (act != null) {
                           for(ActiveClientBattlePokemon p : act) {
                              pnx.append(p.getPNX()).append(",");
                           }
                        }

                        sb.append(' ').append(a.getShowdownId()).append("(队=").append(a.getPokemon() == null ? -1 : a.getPokemon().size()).append(",在场=").append(act == null ? -1 : act.size()).append(':').append(pnx).append(')');
                     }
                  }

                  sb.append('}');
               }
            }

            SingleActionRequest req = battle.getFirstUnansweredRequest();
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 战斗镜像探针 来自卡={} 最小化={} 未答复请求={}{}", new Object[]{fromSide, battle.getMinimised(), req == null ? "无" : String.valueOf(req.getActivePokemon() == null ? "?" : req.getActivePokemon().getPNX()), sb});
         } catch (Throwable t) {
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 战斗镜像探针取不到: {}", t.toString());
         }

      }
   }

   @Inject(
      method = {"drawTile(Lnet/minecraft/client/gui/DrawContext;FLcom/cobblemon/mod/common/client/battle/ActiveClientBattlePokemon;ZILcom/cobblemon/mod/common/api/pokedex/PokedexEntryProgress;ZZZ)V"},
      at = @At("TAIL")
   )
   private void globalbattle$drawMarkRow(GuiGraphics context, float opacity, ActiveClientBattlePokemon actor, boolean leftSide, int index, PokedexEntryProgress dexState, boolean unknownFlag, boolean anotherFlag, boolean compact, CallbackInfo ci) {
      if (index == 0) {
         if (actor != null) {
            try {
               String sideId = actor.getActorShowdownId();
               if (sideId == null || sideId.length() < 2) {
                  return;
               }

               ClientBattle battle = CobblemonClient.INSTANCE.getBattle();
               if (battle == null) {
                  return;
               }

               globalbattle$dumpMirror(battle, sideId);
               int actorsPerSide = battle.getBattleFormat().getBattleType().getActorsPerSide();
               int actorOffset = (Character.digit(sideId.charAt(1), 10) - 1) / 2 * 10;
               int tileY = 10 + (leftSide ? actorOffset : (actorsPerSide - 1) * 10 - actorOffset);
               int tileX = (int)actor.getXDisplacement();
               int tileW = compact ? 128 : 140;
               int tileH = compact ? 28 : 40;
               int portraitD = compact ? 19 : 28;
               int portraitInset = compact ? 4 : 5;
               int rowX = leftSide ? tileX + portraitInset : tileX + tileW - portraitD - portraitInset;
               int rowY = tileY + tileH + 2;
               int anchorX = leftSide ? rowX : rowX + portraitD;
               boolean rightAligned = !leftSide;
               int statusY = rowY + 18 + 2;
               int statY = statusY + 18 + 2;
               logGeometryOnce(sideId, leftSide, index, compact, actorsPerSide, actor.getXDisplacement(), tileY, tileW, tileH);
               List<BattleMarksClientState.View> marks = BattleMarksClientState.of(sideId);
               String status = SystemSwitches.rocoBattleSystem() ? globalbattle$statusName(actor) : null;
               int freezeStacks = globalbattle$markStacks(marks, "freezemark");
               ClientBattlePokemon shown = actor.getBattlePokemon();
               float maxHp = shown == null ? 0.0F : shown.getMaxHp();
               float hpRatio = shown == null ? 0.0F : (shown.isHpFlat() ? shown.getHpValue() / maxHp : shown.getHpValue());
               Species shownSpecies = shown == null ? null : shown.getSpecies();
               boolean freezeImmune = freezeStacks > 0 && MarkCatalog.immuneOnField("freezemark", shownSpecies);
               int barStacks = freezeImmune ? 0 : freezeStacks;
               int freezeCells = FreezeBarRenderer.draw(context, tileX, tileY, leftSide, compact, barStacks, hpRatio);
               StringBuilder types = new StringBuilder();
               if (shownSpecies != null) {
                  for(ElementalType t : shownSpecies.getTypes()) {
                     if (t != null) {
                        if (types.length() > 0) {
                           types.append('/');
                        }

                        types.append(t.getShowdownId());
                     }
                  }
               }

               if ((freezeCells > 0 || freezeImmune) && (Integer)globalbattle$freezeLog.merge(sideId, 1, Integer::sum) <= 2) {
                  GlobalBattleCoreMod.LOGGER.info("[Rocomon] 冻结条 side={} 层={} 免疫={} 种={} 系={} 免={} 冻={}% 血={}/{} flat={} 卡=({},{}) 位置={} 条=({},{}) 画了 {} 格 ={} 实像素 compact={}", new Object[]{sideId, freezeStacks, freezeImmune, shownSpecies == null ? "?" : shownSpecies.getName(), types.toString(), MarkCatalog.immuneTypeOf("freezemark"), FreezeBarRenderer.ratio(barStacks), shown == null ? "?" : shown.getHpValue(), maxHp, shown == null ? "?" : shown.isHpFlat(), tileX, tileY, leftSide ? "(我方)" : "(对面)", tileX + (compact ? (leftSide ? 26 : 5) : (leftSide ? 38 : 5)), tileY + (compact ? 16 : 22), freezeCells, freezeCells * FreezeBarRenderer.pixelsPerGuiUnit(), compact});
               }

               String slot = EnergyClientState.slotOf(sideId, index);
               Map<String, Integer> stages = StatStageSource.forSlot(SystemSwitches.rocoBattleSystem() ? slot : "roco:" + slot);
               String from = "roco";
               if (stages.isEmpty() && SystemSwitches.rocoBattleSystem()) {
                  stages = globalbattle$statChanges(actor);
                  from = "cobblemon";
               }

               int shift = SystemSwitches.rocoBattleSystem() ? 22 : 0;
               EnergyClientState.Snap e = EnergyClientState.forSlot(sideId, index, leftSide);
               int badgeY = rowY - 2;
               int badgeX = leftSide ? tileX + portraitInset : tileX + tileW - portraitInset - 22;
               if (SystemSwitches.rocoBattleSystem()) EnergyUiRenderer.drawBadge(context, badgeX, badgeY, e.energy(), e.max(), e.pending(), !leftSide);
               List<BattleMarksClientState.View> markRow = new ArrayList(marks.size());
               List<BattleMarksClientState.View> statusRow = new ArrayList();

               for(BattleMarksClientState.View v : marks) {
                  if (MarkCatalog.kindOf(v.id()) == MarkCatalog.Kind.MARK) {
                     markRow.add(v);
                  } else {
                     statusRow.add(v);
                  }
               }

               FieldClientState.Current field = FieldClientState.current();
               String fieldId = field.present() ? field.id() : null;
               if (marks.isEmpty() && status == null && fieldId == null) {
                  if (BattleMarksClientState.everReceived() && (Integer)globalbattle$emptyLog.merge(sideId, 1, Integer::sum) <= 2) {
                     GlobalBattleCoreMod.LOGGER.info("[Rocomon] 印记行为空 side={}", sideId);
                  }
               } else {
                  if (globalbattle$rowCapBattle != battle) {
                     globalbattle$rowCapBattle = battle;
                     globalbattle$rowCapSeen.clear();
                  }

                  if ((Integer)globalbattle$rowCapSeen.merge(sideId, 1, Integer::sum) <= 2) {
                     Logger var10000 = GlobalBattleCoreMod.LOGGER;
                     Object[] var10002 = new Object[]{sideId, anchorX, markRow.size(), globalbattle$listText(markRow), statusRow.size(), globalbattle$listText(statusRow), status, fieldId == null ? "无" : field.kind() + ":" + fieldId, null};
                     int var10005 = e.energy();
                     var10002[8] = var10005 + "/" + e.max();
                     var10000.info("[Rocomon] chip 行 side={} 锚点={} 印记行={} 印记清单={} 状态行={} 状态清单={} 状态={} 全场={} 能量条={}", var10002);
                  }

                  MarkChipRenderer.drawRow(context, anchorX, rowY + shift, markRow, (String)null, (String)null, rightAligned, globalbattle$chips);
                  MarkChipRenderer.drawRow(context, anchorX, statusY + shift, statusRow, status, fieldId, rightAligned, globalbattle$chips);
                  if (fieldId != null && globalbattle$fieldLog < 3) {
                     ++globalbattle$fieldLog;
                     GlobalBattleCoreMod.LOGGER.info("[Rocomon] 全场角标 side={} 全场={} 画在第二行 锚点={} y={}", new Object[]{sideId, fieldId, anchorX, statusY + shift});
                  }
               }

               int statCells = MarkChipRenderer.drawStatRow(context, anchorX, statY + shift, stages, rightAligned, globalbattle$chips);
               if (SystemSwitches.rocoBattleSystem()) MarkChipRenderer.drawStatRow(context, anchorX, statY + shift + 20, StatStageSource.forSlot("roco:" + slot), rightAligned, globalbattle$chips);
               if (globalbattle$statRowLog < 6 && !stages.equals(globalbattle$lastStatLog.get(leftSide))) {
                  ++globalbattle$statRowLog;
                  globalbattle$lastStatLog.put(leftSide, new LinkedHashMap(stages));
                  GlobalBattleCoreMod.LOGGER.info("[Rocomon] 属性段位行 side={} 查表键={} 来源={} 画了 {} 格 表={} 锚点={} y={}", new Object[]{sideId, slot, from, statCells, stages, anchorX, statY + shift});
               }
            } catch (Throwable t) {
               if (!globalbattle$renderFailed) {
                  globalbattle$renderFailed = true;
                  GlobalBattleCoreMod.LOGGER.warn("[Rocomon] 印记行渲染失败,本局不再尝试绘制。", t);
               }
            }

         }
      }
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = @At("HEAD")
   )
   private void globalbattle$beginFrame(GuiGraphics context, DeltaTracker counter, CallbackInfo ci) {
      MarkHover.beginFrame();
      globalbattle$resetIfNewBattle();
   }

   private static void globalbattle$resetIfNewBattle() {
      ClientBattle battle = CobblemonClient.INSTANCE.getBattle();
      if (battle == null) {
         globalbattle$lastBattle = null;
      } else if (battle != globalbattle$lastBattle) {
         globalbattle$lastBattle = battle;
         StatStageSource.clear();

         FieldClientState.clear();
         RocoLedgerClientState.clear();
         if (globalbattle$battleSwaps < 12) {
            ++globalbattle$battleSwaps;
            GlobalBattleCoreMod.LOGGER.info("[Rocomon] 换场清缓存：段位/全场/奉献缓存已清空，印记保留当前战斗ID的快照（能量表交给服务端整表替换）（第 {} 次换场）。", globalbattle$battleSwaps);
         }

      }
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = @At("TAIL")
   )
   private void globalbattle$hudProbe(GuiGraphics context, DeltaTracker counter, CallbackInfo ci) {
      if (globalbattle$hoverProbe < 4) {
         ++globalbattle$hoverProbe;
         Minecraft mc = Minecraft.getInstance();
         GlobalBattleCoreMod.LOGGER.info("[Rocomon] 悬停探针 接缝=hud 格子={} 鼠标=({},{}) 屏幕={}x{} 缩放={}", new Object[]{globalbattle$chips.size(), (int)mc.mouseHandler.xpos(), (int)mc.mouseHandler.ypos(), mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight(), mc.getWindow().getGuiScale()});
      }
   }

   private static int globalbattle$markStacks(List<BattleMarksClientState.View> marks, String id) {
      for(BattleMarksClientState.View v : marks) {
         if (id.equals(v.id())) {
            return Math.max(0, v.stacks());
         }
      }

      return 0;
   }

   private static String globalbattle$statusName(ActiveClientBattlePokemon actor) {
      try {
         ClientBattlePokemon mon = actor.getBattlePokemon();
         if (mon == null) {
            return null;
         } else {
            PersistentStatus st = mon.getStatus();
            return st == null ? null : st.getShowdownName();
         }
      } catch (Throwable var3) {
         return null;
      }
   }

   private static Map<String, Integer> globalbattle$statChanges(ActiveClientBattlePokemon actor) {
      try {
         ClientBattlePokemon mon = actor.getBattlePokemon();
         Map<Stat, Integer> raw = mon == null ? null : mon.getStatChanges();
         if (raw != null && !raw.isEmpty()) {
            Map<String, Integer> out = new LinkedHashMap();

            for(Map.Entry<Stat, Integer> e : raw.entrySet()) {
               String id = MarkChipRenderer.canonicalStatId((Stat)e.getKey());
               if (id != null && e.getValue() != null && (Integer)e.getValue() != 0) {
                  out.put(id, (Integer)e.getValue());
               }
            }

            return out;
         } else {
            return Collections.emptyMap();
         }
      } catch (Throwable var7) {
         return Collections.emptyMap();
      }
   }

   @ModifyArg(
      method = {"drawTile(Lnet/minecraft/client/gui/DrawContext;FLcom/cobblemon/mod/common/client/battle/ActiveClientBattlePokemon;ZILcom/cobblemon/mod/common/api/pokedex/PokedexEntryProgress;ZZZ)V"},
      at = @At(
   value = "INVOKE",
   target = "Lcom/cobblemon/mod/common/client/gui/battle/BattleOverlay;drawBattleTile(Lnet/minecraft/client/gui/DrawContext;FFFZLcom/cobblemon/mod/common/pokemon/Species;ILnet/minecraft/text/MutableText;Lcom/cobblemon/mod/common/pokemon/Gender;Lcom/cobblemon/mod/common/pokemon/status/PersistentStatus;Lcom/cobblemon/mod/common/client/render/models/blockbench/PosableState;Lkotlin/Triple;FLcom/cobblemon/mod/common/client/battle/ClientBallDisplay;IFZZZLnet/minecraft/text/MutableText;ZLcom/cobblemon/mod/common/api/pokedex/PokedexEntryProgress;)V"
),
      index = 9
   )
   private PersistentStatus globalbattle$hideNativeStatus(PersistentStatus status) {
      return !SystemSwitches.rocoBattleSystem() ? status : null;
   }
}

