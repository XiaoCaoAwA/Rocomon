{
  name: "Indict Mark",

  markPolarity: "negative",
  markKind: "debuff",
  markMaxStacks: 99,
  markWikiId: "830143",
  markTriggerAt: 2,
  markPercent: 25,
  markImmuneType: "rocoelectric",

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
    if (side.battle.__gbRocoEnabled === true) {
      return side.active.every((p) => !p || !p.hp || this.isImmunePokemon(p));
    }
    return side.active.filter(Boolean).some((pokemon) => this.isImmunePokemon(pokemon));
  },

  markStackTotal(sourceEffect, current) {
    const cap = this.markMaxStacks || 99;
    const want = (sourceEffect && sourceEffect.rocoMarkStacks) || this.markTakeoverStacks || 1;
    return Math.min(cap, (current || 0) + want);
  },

  onSideStart(side, source, sourceEffect) {

    const gateNow = side.battle.dex.conditions.get("rocoenergy");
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
    if (this.effect.isMarkImmune(side)) return false;
    if (this.effectState.stacks >= this.effect.markMaxStacks) return false;
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, this.effectState.stacks);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);

    if (this.effectState.stacks >= this.effect.markTriggerAt) this.effect.discharge.call(this, side);
    return true;
  },

  discharge(side) {
    const at = this.effect.markTriggerAt;
    for (const pokemon of side.active) {
      if (!pokemon || !pokemon.hp) continue;
      if (this.__gbRocoEnabled === true && this.effect.isImmunePokemon(pokemon)) continue;

      const damage = this.dex.conditions.get("rocochart").statusDamage(this, pokemon, "rocoelectric", this.effect.markPercent);
      this.damage(damage, pokemon, pokemon, this.effect);
    }
    const left = Math.max(0, (this.effectState.stacks || 0) - at);
    if (!left) {

      side.removeSideCondition(this.effect.id);
      return false;
    }
    this.effectState.stacks = left;

    this.add("-sidestart", side, this.effect.name, left);
    return true;
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
