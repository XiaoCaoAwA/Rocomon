package com.globalbattle.api;

public class MarkState {
   public final String id;
   public String displayName;
   public int stacks = 1;
   public int sinceTurn;

   public MarkState(String id, int sinceTurn) {
      this.id = id;
      this.sinceTurn = sinceTurn;
   }

   public String toString() {
      return this.id + "x" + this.stacks;
   }
}
