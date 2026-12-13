{
  name: "Sura Mark",

  markPolarity: "negative",
  markKind: "mark",

  markSlotBound: true,

  markArt: "suracemark",
  markMaxStacks: 99,
  markWikiId: "830138",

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
    const stats = ["atk", "def", "spa", "spd", "spe"];
    const boosts = {};
    for (let i = 0; i < 5 * stacks; i++) {
      const s = stats[Math.floor(this.random(stats.length))];
      boosts[s] = (boosts[s] || 0) - 1;
    }

    this.boost(boosts, target, null, this.effect);
  },
}
