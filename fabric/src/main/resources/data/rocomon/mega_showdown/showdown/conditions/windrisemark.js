{
  name: "Windrise Mark",

  markPolarity: "positive",
  markKind: "mark",
  markMaxStacks: 99,
  markWikiId: "830020",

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

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },

  onBasePower(basePower, attacker, defender, move) {
    if (move.category === "Status" || !defender || defender.fainted) return;

    const first = this.__gbRocoEnabled
      ? this.dex.conditions.get("rocooptics").movedFirst(this, attacker, defender, move)
      : move.priority > 0 || attacker.getStat("spe") > defender.getStat("spe");
    if (!first) return;
    const stacks = this.effectState.stacks || 1;
    return this.chainModify(1 + stacks / 5);
  },
}
