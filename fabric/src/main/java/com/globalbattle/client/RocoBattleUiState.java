package com.globalbattle.client;

import com.cobblemon.mod.common.client.CobblemonClient;
import com.globalbattle.rules.SystemSwitches;
import com.globalbattle.settings.ModePolicy;

public final class RocoBattleUiState {
   public enum Panel { NONE, SKILLS, PARTY, BAG, RUN }
   private static Panel panel = Panel.NONE;
   private static int hovered = -1;
   private RocoBattleUiState() { }
   public static boolean rocoBattle() {
      var battle = CobblemonClient.INSTANCE.getBattle();
      return battle != null && battle.getBattleFormat() != null && ModePolicy.roco(battle.getBattleFormat());
   }
   // Summary and PC also render outside battle, where SystemSync supplies the player's preference.
   public static boolean rocoDisplay() {
      return CobblemonClient.INSTANCE.getBattle() == null ? SystemSwitches.rocoBattleSystem() : rocoBattle();
   }
   public static Panel panel() { return panel; }
   public static void panel(Panel value) { panel = value; }
   public static int hovered() { return hovered; }
   public static void hovered(int value) { hovered = value; }
   public static void close() { panel = Panel.NONE; hovered = -1; }
}
