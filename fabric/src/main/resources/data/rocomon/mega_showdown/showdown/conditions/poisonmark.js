{
  name: "Poison Mark",

  markPolarity: "negative",
  markKind: "debuff",
  markMaxStacks: 99,

  markWikiId: "830077",
  markTakeoverStacks: 1,

  markImmuneType: "rocopoison",

  isImmunePokemon(pokemon) {

    const want = this.markImmuneType;
    if (!want) return false;
    const twin = want.indexOf("roco") === 0 ? want.slice(4) : want;
    return pokemon.getTypes().some((t) => {
      const id = String(t).toLowerCase().replace(/[^a-z0-9]/g, "");
      return id === want || id === twin;
    });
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
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
  },

  onSideRestart(side, source, sourceEffect) {

    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (gateNow && gateNow.exists && typeof gateNow.rocoOn === "function"
        && gateNow.rocoOn() === false) return false;
    if (this.effect.isMarkImmune(side)) return false;
    if (this.effectState.stacks >= this.effect.markMaxStacks) return false;
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, this.effectState.stacks);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
    return true;
  },

  onSideResidualOrder: 26,
  onSideResidualSubOrder: 7,
  onSideResidual(side) {

    const stacks = this.effectState.stacks || 1;
    for (const pokemon of side.active) {
      if (!pokemon || !pokemon.hp) continue;
      if (this.effect.isImmunePokemon(pokemon)) continue;

      this.damage(Math.max(1, Math.floor(pokemon.maxhp * 3 * stacks / 100)), pokemon, pokemon, this.effect);
    }
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
