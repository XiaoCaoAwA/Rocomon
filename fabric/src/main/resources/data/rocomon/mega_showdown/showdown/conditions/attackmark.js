{
  name: "Attack Mark",

  markPolarity: "positive",
  markKind: "mark",

  markMaxStacks: 99,
  markStageCeiling: 6,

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

  markStages() {
    return Math.min(this.effectState.stacks || 1, this.effect.markStageCeiling || 6);
  },

  markMultiplier() {
    return (2 + this.effect.markStages.call(this)) / 2;
  },

  onModifyAtk(atk) {
    if (this.__gbRocoEnabled) return;
    return this.chainModify(this.effect.markMultiplier.call(this));
  },

  onModifySpA(spa) {
    if (this.__gbRocoEnabled) return;
    return this.chainModify(this.effect.markMultiplier.call(this));
  },

  onBasePower(basePower, attacker, defender, move) {
    if (!this.__gbRocoEnabled || !basePower || move.category === "Status") return;
    return this.chainModify([10 + this.effectState.stacks, 10]);
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
