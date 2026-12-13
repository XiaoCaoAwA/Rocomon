{
  name: "Star Mark",

  markPolarity: "negative",
  markKind: "mark",
  markMaxStacks: 99,

  starMarkPercent: 5,

  markStackTotal(sourceEffect, current) {
    const cap = this.markMaxStacks || 99;
    const want = (sourceEffect && sourceEffect.rocoMarkStacks) || this.markTakeoverStacks || 1;
    return Math.min(cap, (current || 0) + want);
  },

  onSideStart(side, source, sourceEffect) {

    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (this.effect.markKind === "mark") {
      for (const id in side.sideConditions) {
        const other = this.dex.conditions.getByID(id);
        if (other.id !== this.effect.id && other.markKind === "mark"
            && other.markPolarity === this.effect.markPolarity) side.removeSideCondition(other.id);
      }
    }
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, 0);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
  },

  onSideRestart(side, source, sourceEffect) {

    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (this.effectState.stacks >= this.effect.markMaxStacks) return false;
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, this.effectState.stacks);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
    return true;
  },

  onHitPriority: -19,
  onHit(target, source, move) {
    const stacks = this.effectState.stacks || 0;
    if (!stacks || !target || !target.hp) return;

    if (String((move && move.type) || "").toLowerCase() === "rocomagic") return;
    this.effectState.stacks = 0;

    this.damage(Math.max(1, Math.floor((target.maxhp * this.effect.starMarkPercent * stacks) / 100)),
      target, source || null, this.effect);
    target.side.removeSideCondition(this.effect.id);
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
