{
  name: "Sprout Mark",

  markPolarity: "positive",
  markKind: "mark",
  markMaxStacks: 99,
  markWikiId: "830124",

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

  onAfterBoost(boost, target, source, effect) {
    if (!boost || !target || !target.hp) return;

    if (target.side !== this.effectState.target) return;
    if (!Object.keys(boost).some((k) => boost[k] > 0)) return;

    target.side.addSideCondition(this.effect.id, target, { id: this.effect.id, rocoMarkStacks: 1 });
  },
}
