package com.globalbattle.api;

public class MoveUsageRecord {
   public String userPNX;
   public String targetPNX;
   public String moveId;
   public String moveName;
   public String type;
   public String damageClass;
   public int basePower = -1;
   public int priority;
   public boolean hit = true;
   public boolean crit;
   public int damageDealt = -1;
   public double effectiveness = (double)-1.0F;
   public long recordedAtTick;
   public int turnNumber;

   public String summarize() {
      String var10000 = this.userPNX == null ? "?" : this.userPNX;
      return var10000 + " 使用 " + (this.moveName == null ? this.moveId : this.moveName) + " [类型=" + (this.type == null ? "?" : this.type) + ", 威力=" + this.basePower + ", 分类=" + this.damageClass + (this.crit ? ", 会心" : "") + (this.hit ? "" : ", 未命中") + ", 目标=" + (this.targetPNX == null ? "-" : this.targetPNX) + "]";
   }
}
