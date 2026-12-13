{
  name: "Paralyze Mark",

  markPolarity: "negative",
  markKind: "debuff",

  markMaxStacks: 1,
  markPriorityPenalty: 1,

  markImmuneTypes: ["rocoelectric", "electric"],

  isImmunePokemon(pokemon) {

    const wants = this.markImmuneTypes || [];
    return pokemon.getTypes().some((t) => wants.indexOf(String(t).toLowerCase().replace(/[^a-z0-9]/g, "")) >= 0);
  },

  isMarkImmune(side) {
    return side.active.filter(Boolean).some((pokemon) => this.isImmunePokemon(pokemon));
  },

  markStackTotal(sourceEffect, current) {
    const cap = this.markMaxStacks || 99;
    const want = (sourceEffect && sourceEffect.rocoMarkStacks) || this.markTakeoverStacks || 1;
    return Math.min(cap, (current || 0) + want);
  },

  onSideStart(side, source, sourceEffect) {

    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (gateNow && gateNow.exists && typeof gateNow.rocoOn === "function"
        && gateNow.rocoOn() === false) return false;
    if (this.effect.isMarkImmune(side)) return false;

    if (this.effect.markKind === "mark") {
      for (const id in side.sideConditions) {
        const other = this.dex.conditions.getByID(id);
        if (other.id !== this.effect.id && other.markKind === "mark"
            && other.markPolarity === this.effect.markPolarity) side.removeSideCondition(other.id);
      }
    }
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, 0);

    this.effectState.armed = 0;
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
  },

  onSideRestart(side, source, sourceEffect) {

    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (gateNow && gateNow.exists && typeof gateNow.rocoOn === "function"
        && gateNow.rocoOn() === false) return false;
    if (this.effect.isMarkImmune(side)) return false;

    this.effectState.armed = 0;
    return false;
  },

  onModifyPriority(priority, pokemon, target, move) {
    if (!this.effectState.armed) return;

    if (pokemon && this.effect.isImmunePokemon(pokemon)) return;
    return priority - (this.effect.markPriorityPenalty || 1);
  },

  onSideResidualOrder: 26,

  onSideResidualSubOrder: 20,
  onSideResidual(side) {
    if (this.effectState.armed) {
      side.removeSideCondition(this.effect.id);
      return;
    }
    this.effectState.armed = 1;
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
