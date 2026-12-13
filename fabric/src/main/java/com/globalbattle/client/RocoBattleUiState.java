package com.globalbattle.client;

public final class RocoBattleUiState {
   public enum Panel { NONE, SKILLS, PARTY, BAG, RUN }
   private static Panel panel = Panel.NONE;
   private static int hovered = -1;
   private RocoBattleUiState() { }
   public static Panel panel() { return panel; }
   public static void panel(Panel value) { panel = value; }
   public static int hovered() { return hovered; }
   public static void hovered(int value) { hovered = value; }
   public static void close() { panel = Panel.NONE; hovered = -1; }
}
