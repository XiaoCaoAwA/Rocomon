{
  name: "Spirit Mark",

  markPolarity: "negative",
  markKind: "mark",

  markSlotBound: true,
  markMaxStacks: 10,
  markWikiId: "830016",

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

  onSwitchInPriority: 1,
  onSwitchIn(target) {
    if (!target || !target.hp) return;
    const stacks = this.effectState.stacks || 1;
    const battle = target.battle || this.battle;
    const cond = battle.dex.conditions.get("rocoenergy");
    if (!cond.exists || !cond.addEnergy) return;
    cond.installBothSides(battle, target);

    cond.addEnergy(battle, target, -stacks);
  },
}
