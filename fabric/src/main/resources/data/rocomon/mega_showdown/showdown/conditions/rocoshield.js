{
  name: "Roco Shield",

  onDamagePriority: -100,
  onDamage(damage, target, source, effect) {
    if (this.effectState.left === 0 && source?.side !== target.side && effect?.effectType === "Move") {
      if (this.effectState.absorb && damage > 0) {
        this.heal(damage, target, target, this.dex.moves.get("wuweizhixin"));
      }
      return 0;
    }
    if (this.effectState.survive && damage >= target.hp) return Math.max(0, target.hp - 1);
  },

  onSourceModifyDamage(damage, source, target, move) {
    const left = this.effectState.left;
    /* Full protection converts the final, unmodified hit in onDamage. */
    if (typeof left !== "number" || left === 0) return;
    return this.chainModify(left);
  },
}
