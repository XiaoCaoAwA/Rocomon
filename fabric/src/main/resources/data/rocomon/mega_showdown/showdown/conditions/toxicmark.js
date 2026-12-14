{
  name: "Toxic Mark",

  markPolarity: "negative",
  markKind: "mark",
  markMaxStacks: 99,
  markWikiId: "830029",

  markStackTotal(sourceEffect, current) {
    const cap = this.markMaxStacks || 99;
    const want = (sourceEffect && sourceEffect.rocoMarkStacks) || 1;
    return Math.min(cap, (current || 0) + want);
  },

  onSideStart(side, source, sourceEffect) {

    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (gateNow && gateNow.exists && typeof gateNow.rocoOn === "function"
        && gateNow.rocoOn() === false) return false;
    if (this.effect.markKind === "mark") {

      if (this.effect.markKind === "mark") {
      for (const id in side.sideConditions) {
      const other = this.dex.conditions.getByID(id);
      if (other.id !== this.effect.id && other.markKind === "mark"
      && other.markPolarity === this.effect.markPolarity) side.removeSideCondition(other.id);
      }
      }
    }
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, 0);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
  },

  onSideRestart(side, source, sourceEffect) {

    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (gateNow && gateNow.exists && typeof gateNow.rocoOn === "function"
        && gateNow.rocoOn() === false) return false;
    if (this.effectState.stacks >= this.effect.markMaxStacks) return false;
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, this.effectState.stacks);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
    return true;
  },

  onSideResidualOrder: 26,

  onSideResidualSubOrder: 11,
  onSideResidual(side) {

    const stacks = this.effectState.stacks || 1;
    for (const pokemon of side.active) {
      if (!pokemon || !pokemon.hp) continue;

      const damage = this.dex.conditions.get("rocochart").statusDamage(this, pokemon, "rocopoison", 3, stacks);
      this.damage(damage, pokemon, pokemon, this.effect);
    }
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
