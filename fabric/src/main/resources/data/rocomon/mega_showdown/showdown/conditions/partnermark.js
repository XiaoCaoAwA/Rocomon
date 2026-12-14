{
  name: "Partner Mark",
  markPolarity: "positive",
  markKind: "ability",
  markMaxStacks: 99,
  markWikiId: "200191",
  noCopy: true,

  /* A personal volatile is discarded on switch-out and cannot be passed to a teammate. */
  onStart() {
    this.effectState.stacks = 1;
  },

  onRestart() {
    if (this.effectState.stacks >= this.effect.markMaxStacks) return false;
    this.effectState.stacks++;
    return true;
  },

  onModifyAtk(atk) {
    return this.chainModify(5 + this.effectState.stacks, 5);
  },

  onModifyDef(def) {
    return this.chainModify(5 + this.effectState.stacks, 5);
  },

  onModifySpe(spe) {
    return this.chainModify(5 + this.effectState.stacks, 5);
  },
}
