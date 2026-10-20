package com.globalbattle.api;

import java.util.ArrayDeque;
import java.util.Deque;

public class PokemonMemory {
   public final String pnx;
   public String speciesId;
   public String displayName;
   public String primaryType;
   public String secondaryType;
   public String sideId;
   public final Deque<MoveUsageRecord> lastUsedMoves = new ArrayDeque();
   public final Deque<MoveUsageRecord> lastReceivedMoves = new ArrayDeque();
   public int timesFainted;

   public PokemonMemory(String pnx) {
      this.pnx = pnx;
   }

   private static void push(Deque<MoveUsageRecord> q, MoveUsageRecord r, int cap) {
      q.addFirst(r);

      while(q.size() > cap) {
         q.removeLast();
      }

   }

   public void recordUsed(MoveUsageRecord r) {
      push(this.lastUsedMoves, r, 16);
   }

   public void recordReceived(MoveUsageRecord r) {
      push(this.lastReceivedMoves, r, 16);
   }

   public void clearCombatHistory() {
      this.lastUsedMoves.clear();
      this.lastReceivedMoves.clear();
   }

   public MoveUsageRecord lastMoveUsedBefore(int turn) {
      if (turn <= 1) {
         return null;
      } else {
         for(MoveUsageRecord r : this.lastUsedMoves) {
            if (r.turnNumber > 0 && r.turnNumber < turn) {
               return r;
            }
         }

         return null;
      }
   }

   public String lastTypeUsedBefore(int turn) {
      MoveUsageRecord r = this.lastMoveUsedBefore(turn);
      return r == null ? null : r.type;
   }

   public MoveUsageRecord lastMoveReceivedBefore(int turn) {
      if (turn <= 1) {
         return null;
      } else {
         for(MoveUsageRecord r : this.lastReceivedMoves) {
            if (r.turnNumber > 0 && r.turnNumber < turn) {
               return r;
            }
         }

         return null;
      }
   }

   public String lastReceivedTypeBefore(int turn) {
      MoveUsageRecord r = this.lastMoveReceivedBefore(turn);
      return r == null ? null : r.type;
   }

   public String lastMoveTypeUsed() {
      MoveUsageRecord r = (MoveUsageRecord)this.lastUsedMoves.peekFirst();
      return r == null ? null : r.type;
   }

   public String lastReceivedType() {
      MoveUsageRecord r = (MoveUsageRecord)this.lastReceivedMoves.peekFirst();
      return r == null ? null : r.type;
   }

   public MoveUsageRecord lastMoveUsed() {
      return (MoveUsageRecord)this.lastUsedMoves.peekFirst();
   }

   public MoveUsageRecord lastMoveReceived() {
      return (MoveUsageRecord)this.lastReceivedMoves.peekFirst();
   }
}
