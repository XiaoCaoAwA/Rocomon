{
  name: "Roco Youyi",
  markPolarity: "positive",
  markKind: "buff",
  markArt: "rocoyouyi",
  markMaxStacks: 99,
  onSideStart(side) {
    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    this.effectState.stacks = 1;
    this.add("-sidestart", side, this.effect.name, 1);
  },
  onSideResidual(side) {
    const source = this.effectState.source;
    if (!source || !source.hp || !source.isActive || !source.volatiles.twoturnmove || !source.hasAbility("youyi")) side.removeSideCondition(this.effect.id);
  },
  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
