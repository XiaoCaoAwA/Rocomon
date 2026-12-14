package com.globalbattle.client.config;

import com.globalbattle.config.WildRates;
import com.globalbattle.rules.SystemSwitches;
import com.globalbattle.settings.SettingsRequest;
import com.globalbattle.settings.SettingsState;
import com.globalbattle.settings.WildRatesNetwork;
import java.io.IOException;
import java.math.BigDecimal;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class SystemsConfigScreen extends Screen {
   private static final String[] LABELS = {"常规炫彩 (%)", "黑白 (%)", "污染 (%)"};
   private final Screen parent;
   private boolean roco;
   private boolean requested;
   private boolean waiting;
   private boolean ready;
   private boolean ask = true;
   private String status = "";

   private final String[] inputs = {"", "", ""};
   private WildRates confirmed;
   private WildRates draft;
   private long revision;
   private boolean online;
   private boolean ratesEditable;
   private boolean saving;
   private String ratesStatus = "";
   private String preview = "";
   private Button saveRates;
   private int top;

   public SystemsConfigScreen(Screen parent) {
      super(Component.literal("Rocomon 系统设置"));
      this.parent = parent;
      this.roco = SystemSwitches.rocoBattleSystem();
   }

   @Override
   protected void init() {
      if (!requested) {
         requested = true;
         online = minecraft != null && minecraft.getConnection() != null;
         if (online) {
            if (ClientPlayNetworking.canSend(SettingsRequest.ID)) {
               waiting = true;
               status = "正在读取服务端设置……";
               ClientPlayNetworking.send(new SettingsRequest(false, false, false, false, false));
            } else {
               status = "服务端未提供模式设置。";
            }
            if (ClientPlayNetworking.canSend(WildRatesNetwork.Request.ID)) {
               ratesStatus = "正在读取刷新概率……";
               ClientPlayNetworking.send(WildRatesNetwork.Request.query());
            } else {
               ratesStatus = "当前服务器不支持修改刷新概率。";
            }
         } else {
            ready = true;
            status = "当前修改本机设置。";
            var store = WildRates.store();
            store.reload();
            loadRates(true, store.revision(), store.current(),
                  store.invalid() ? "配置文件有误，当前显示上次有效概率。" : "");
         }
      }

      top = Math.max(4, (height - 224) / 2);
      int x = width / 2 - 155;
      addToggle(x, top + 17, true);
      addToggle(x, top + 41, false);
      Button apply = Button.builder(Component.literal("应用模式"), button -> applyMode())
            .bounds(x, top + 65, 150, 20).build();
      apply.active = ready && !waiting;
      addRenderableWidget(apply);
      addRenderableWidget(Button.builder(Component.literal("返回"), button -> onClose())
            .bounds(x + 160, top + 65, 150, 20).build());

      for (int i = 0; i < inputs.length; i++) {
         int index = i;
         EditBox box = new EditBox(font, x + i * 106 + 1, top + 141, 96, 18, Component.literal(LABELS[i]));
         box.setMaxLength(48);
         box.setValue(inputs[i]);
         box.setEditable(ratesEditable && !saving);
         box.active = ratesEditable && !saving;
         box.setTextColorUneditable(0xB0B0B0);
         box.setResponder(value -> {
            inputs[index] = value;
            ratesStatus = "";
            validateRates();
         });
         addRenderableWidget(box);
      }
      saveRates = addRenderableWidget(Button.builder(Component.literal("保存刷新概率"), button -> applyRates())
            .bounds(x, top + 181, 310, 20).build());
      validateRates();
   }

   private String caption(boolean mode) {
      return mode ? (online ? "我的模式　" : "本机默认模式　") + (roco ? "洛克系统" : "宝可梦系统")
            : "普通对战前询问模式　" + (ask ? "是" : "否（记住选择）");
   }

   private void addToggle(int x, int y, boolean mode) {
      Button toggle = Button.builder(Component.literal(caption(mode)), button -> {
         if (mode) roco = !roco;
         else ask = !ask;
         button.setMessage(Component.literal(caption(mode)));
      }).bounds(x, y, 310, 20).build();
      toggle.active = ready && !waiting;
      addRenderableWidget(toggle);
   }

   private void applyMode() {
      if (!ready || waiting) return;
      if (online) {
         if (minecraft.getConnection() == null || !ClientPlayNetworking.canSend(SettingsRequest.ID)) return;
         waiting = true;
         status = "正在应用设置……";
         ClientPlayNetworking.send(new SettingsRequest(true, roco, SystemSwitches.spawnsRoco(), SystemSwitches.spawnsVanilla(), !ask));
      } else {
         SystemSwitches.save(roco, SystemSwitches.spawnsRoco(), SystemSwitches.spawnsVanilla());
         status = "本机设置已保存。";
      }
      rebuildWidgets();
   }

   public void receive(SettingsState state) {
      ready = true;
      roco = state.roco();
      ask = !state.remembered();
      waiting = false;
      status = state.message();
      rebuildWidgets();
   }

   private void validateRates() {
      draft = null;
      preview = "";
      if (confirmed != null) {
         try {
            draft = WildRates.parse(inputs[0], inputs[1], inputs[2]);
            BigDecimal rest = BigDecimal.valueOf(100).subtract(BigDecimal.valueOf(draft.chromaPercent()))
                  .subtract(BigDecimal.valueOf(draft.blackWhitePercent())).subtract(BigDecimal.valueOf(draft.pollutionPercent()));
            String normal = rest.stripTrailingZeros().toPlainString();
            if (normal.length() > 12) normal = "约 " + rest.setScale(6, java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
            preview = "三类互斥，剩余 " + normal + "% 为普通外观";
         } catch (IllegalArgumentException ex) {
            preview = ex.getMessage();
         }
      }
      saveRates.active = ratesEditable && !saving && draft != null;
   }

   private void loadRates(boolean canEdit, long stamp, WildRates rates, String message) {
      ratesEditable = canEdit;
      saving = false;
      confirmed = rates;
      revision = stamp;
      inputs[0] = WildRates.format(rates.chromaPercent());
      inputs[1] = WildRates.format(rates.blackWhitePercent());
      inputs[2] = WildRates.format(rates.pollutionPercent());
      ratesStatus = message;
   }

   public void receiveRates(WildRatesNetwork.State state) {
      if (!online) return;
      loadRates(state.editable(), state.revision(), state.rates(), state.message());
      rebuildWidgets();
   }

   private void applyRates() {
      if (!ratesEditable || saving || draft == null) return;
      if (online) {
         if (minecraft.getConnection() == null || !ClientPlayNetworking.canSend(WildRatesNetwork.Request.ID)) {
            ratesStatus = "服务器连接已断开。";
            return;
         }
         saving = true;
         ratesStatus = "正在保存刷新概率……";
         ClientPlayNetworking.send(WildRatesNetwork.Request.update(revision, draft));
      } else {
         var store = WildRates.store();
         store.reload();
         if (store.revision() != revision) {
            loadRates(true, store.revision(), store.current(), "配置文件已修改，请按最新值重新输入。");
         } else {
            try {
               store.save(draft);
               loadRates(true, store.revision(), store.current(), "本机刷新概率已保存。");
            } catch (IOException | SecurityException ex) {
               ratesStatus = "概率保存失败，请检查配置目录写入权限。";
            }
         }
      }
      rebuildWidgets();
   }

   @Override
   public void onClose() {
      if (minecraft != null) minecraft.setScreen(parent);
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      int center = width / 2;
      graphics.drawCenteredString(font, title, center, top, 0xFFFFFF);
      int statusY = top + 89;
      for (var line : font.split(Component.literal(status), Math.min(310, width - 8))) {
         graphics.drawCenteredString(font, line, center, statusY, 0xC5C5C5);
         statusY += font.lineHeight;
      }
      graphics.drawCenteredString(font, "野外刷新概率", center, top + 110, 0xFFE291);
      for (int i = 0; i < LABELS.length; i++) {
         graphics.drawCenteredString(font, LABELS[i], center + (i - 1) * 106, top + 127, 0xFFFFFF);
      }
      graphics.drawCenteredString(font, preview, center, top + 166, draft == null ? 0xFF8B80 : 0x9BE8DD);
      String help = ratesStatus;
      if (help.isEmpty()) help = ratesEditable ? "输入 0 到 100 的百分数，支持小数。" : "仅房主或管理员可修改刷新概率。";
      graphics.drawCenteredString(font, help, center, top + 209, 0xC5C5C5);
   }
}
