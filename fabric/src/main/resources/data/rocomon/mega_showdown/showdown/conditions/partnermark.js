{
  name: "Partner Mark",

  markPolarity: "positive",
  markKind: "mark",

  markMaxStacks: 1,

  markWikiId: "200191",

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

  onModifyAtk(atk) {
    return this.chainModify(1.2);
  },

  onModifyDef(def) {
    return this.chainModify(1.2);
  },

  onModifySpe(spe) {
    return this.chainModify(1.2);
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
