{
  name: "Roco Ground Power",
  markPolarity: "positive",
  markKind: "buff",
  markArt: "rocogroundpower",
  markMaxStacks: 99,
  onSideStart(side, source) {
    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    const stacks = Math.min(this.effect.markMaxStacks, source?.m?.huhuzhuIceMoves || 1);
    if (!(stacks > 0)) return false;
    this.effectState.stacks = stacks;
    this.add("-sidestart", side, this.effect.name, stacks);
  },
  onSideResidual(side) {
    const source = this.effectState.source;
    if (!source || !source.hp || !source.isActive || !source.hasAbility("huhuzhu")) side.removeSideCondition(this.effect.id);
  },
  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
