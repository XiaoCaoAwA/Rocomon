{
  name: "Buildup Mark",

  markPolarity: "positive",
  markKind: "mark",
  markMaxStacks: 99,
  markWikiId: "830068",

  markStackTotal(sourceEffect, current, side) {
    const cap = side.battle.__gbRocoEnabled ? this.markMaxStacks : 10;
    const want = (sourceEffect && sourceEffect.rocoMarkStacks) || this.markTakeoverStacks || 1;
    return Math.min(cap, (current || 0) + want);
  },

  onSideStart(side, source, sourceEffect) {

    if (this.effect.markKind === "mark") {
      for (const id in side.sideConditions) {
        const other = this.dex.conditions.getByID(id);
        if (other.id !== this.effect.id && other.markKind === "mark"
            && other.markPolarity === this.effect.markPolarity) side.removeSideCondition(other.id);
      }
    }
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, 0, side);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
  },

  onSideRestart(side, source, sourceEffect) {

    const next = this.effect.markStackTotal(sourceEffect, this.effectState.stacks, side);
    if (next <= this.effectState.stacks) return false;
    this.effectState.stacks = next;
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
    return true;
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },

  onBasePower(basePower, attacker, defender, move) {
    if (move.category === "Status") return;
    const stacks = this.effectState.stacks || 1;
    return this.chainModify(1 + (3 * stacks) / 10);
  },

  onAfterMove(pokemon) {
    if (this.__gbRocoEnabled) return;

    const move = pokemon.lastMove;
    if (move && !move.noPPBoosts) pokemon.deductPP(move.id, this.effectState.stacks || 1);
  },
}
