{
  name: "Freeze Mark",

  markPolarity: "negative",
  markKind: "debuff",
  markMaxStacks: 20,
  markTakeoverStacks: 1,
  markWikiId: "830076",
  markFreezePercent: 5,

  markFreezeCap: 100,
  markImmuneType: "rocoice",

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

  freezeRatio(stacks) {
    return Math.min(this.markFreezeCap, this.markFreezePercent * (stacks || 0));
  },

  markStackTotal(sourceEffect, current) {
    const cap = this.markMaxStacks || 99;
    const want = (sourceEffect && sourceEffect.rocoMarkStacks) || this.markTakeoverStacks || 1;
    return Math.min(cap, (current || 0) + want);
  },

  askLanded(handler, side, source, markId) {
    if (!source || !source.ability) return;

    const ab = side.battle.dex.abilities.get(source.ability);
    if (ab && ab.exists && typeof ab.rocoMarkLanded === "function") {
      ab.rocoMarkLanded(handler, side, source, markId);
    }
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

    this.effect.askLanded(this, side, source, this.effect.id);
  },

  onSideRestart(side, source, sourceEffect) {

    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (gateNow && gateNow.exists && typeof gateNow.rocoOn === "function"
        && gateNow.rocoOn() === false) return false;
    if (this.effect.isMarkImmune(side)) return false;
    if (this.effectState.stacks >= this.effect.markMaxStacks) return false;
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, this.effectState.stacks);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);

    this.effect.askLanded(this, side, source, this.effect.id);
    return true;
  },

  onSideResidualOrder: 26,
  onSideResidualSubOrder: 9,
  onSideResidual(side) {

    if (this.effect.isMarkImmune(side)) return;
    const ratio = this.effect.freezeRatio(this.effectState.stacks);
    if (!ratio) return;
    for (const pokemon of side.active) {
      if (!pokemon || !pokemon.hp) continue;
      if (pokemon.hp > Math.floor(pokemon.maxhp * ratio / 100)) continue;

      this.damage(pokemon.hp, pokemon, pokemon, this.effect);
    }
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
