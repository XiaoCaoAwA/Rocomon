package com.globalbattle.client.mixin;

import com.cobblemon.mod.common.api.pokedex.entry.PokedexEntry;
import com.cobblemon.mod.common.api.pokedex.entry.PokedexForm;
import com.cobblemon.mod.common.client.gui.pokedex.PokedexGUI;
import com.cobblemon.mod.common.client.gui.pokedex.widgets.StatsWidget;
import com.globalbattle.client.RidingStatsHint;
import com.globalbattle.rules.ModeProfileResolver;
import com.globalbattle.rules.SystemSwitches;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Follow the synchronized player mode. Do not store a second, global preview mode. */
@Mixin(PokedexGUI.class)
public abstract class PokedexModeRefreshMixin {
    @Shadow(remap = false) private PokedexEntry selectedEntry;
    @Shadow(remap = false) private PokedexForm selectedForm;
    @Unique private boolean rocomon$lastMode;
    @Unique private long rocomon$revision;

    @Inject(method = "init", at = @At("HEAD"), remap = false, require = 1)
    private void rocomon$onOpen(CallbackInfo ci) {
        rocomon$lastMode = SystemSwitches.rocoBattleSystem();
        rocomon$revision = ModeProfileResolver.revision();
    }

    @Inject(method = "tick", at = @At("HEAD"), remap = false, require = 1)
    private void rocomon$refreshNativeWidgets(CallbackInfo ci) {
        boolean mode = SystemSwitches.rocoBattleSystem();
        long revision = ModeProfileResolver.revision();
        if (mode != rocomon$lastMode || revision != rocomon$revision) {
            rocomon$lastMode = mode;
            rocomon$revision = revision;
            // updateFilters(true) resets the selected species. Only refresh the active tab.
            ((PokedexGUI)(Object)this).updateTabInfoElement();
        }
    }

    @Inject(method = "method_25394(Lnet/minecraft/class_332;IIF)V", at = @At("TAIL"), remap = false, require = 0)
    private void rocomon$rideRanges(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        var dex = (PokedexGUI) (Object) this;
        if (selectedEntry == null || selectedForm == null || !(dex.tabInfoElement instanceof StatsWidget stats)
            || !stats.visible || stats.getSelectedStatTypeIndex() != StatsWidget.STAT_TYPE_RIDE) return;
        // Keep the native arrows and boost-bar tooltip untouched. The header and left-hand
        // names/numbers expose every range together, including stats with no possible boost.
        int x = mouseX - stats.getPX(), y = mouseY - stats.getPY();
        if (x < 8 || y < -10 || y >= 40 || x >= (y < 9 ? 131 : 54)) return;
        var lines = RidingStatsHint.lines(selectedEntry.getSpeciesId(), selectedForm.getDisplayForm(),
            stats.getRideProperties(), stats.getSelectedRideBehavioursIndex(), null);
        if (!lines.isEmpty()) graphics.renderComponentTooltip(Minecraft.getInstance().font, lines, mouseX, mouseY);
    }
}
