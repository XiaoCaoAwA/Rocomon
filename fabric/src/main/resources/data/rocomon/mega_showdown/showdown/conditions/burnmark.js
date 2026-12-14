{
  name: "Burn Mark",

  markPolarity: "negative",
  markKind: "debuff",
  markMaxStacks: 99,
  markTakeoverStacks: 1,
  markWikiId: "830071",
  markPercent: 2,
  markImmuneType: "rocofire",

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
    const previous = this.effectState.stacks || 0;
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, 0);
    if (this.__gbRocoEnabled) this.dex.conditions.get("rocoacademy").applied(side,source,sourceEffect,this.effect.id,this.effectState.stacks - previous);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
  },

  onSideRestart(side, source, sourceEffect) {

    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (gateNow && gateNow.exists && typeof gateNow.rocoOn === "function"
        && gateNow.rocoOn() === false) return false;
    if (this.effect.isMarkImmune(side)) return false;
    if (this.effectState.stacks >= this.effect.markMaxStacks) return false;
    const previous = this.effectState.stacks || 0;
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, this.effectState.stacks);
    if (this.__gbRocoEnabled) this.dex.conditions.get("rocoacademy").applied(side,source,sourceEffect,this.effect.id,this.effectState.stacks - previous);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
    return true;
  },

  onSideResidualOrder: 26,
  onSideResidualSubOrder: 8,
  onSideResidual(side) {

    if (this.effect.isMarkImmune(side)) return;
    const stacks = this.effectState.stacks || 1;
    const percent = this.effect.markPercent;
    for (const pokemon of side.active) {
      if (!pokemon || !pokemon.hp) continue;
      if (this.__gbRocoEnabled === true && this.effect.isImmunePokemon(pokemon)) continue;

      const damage = this.dex.conditions.get("rocochart").statusDamage(this, pokemon, "rocofire", percent, stacks);
      this.damage(damage, pokemon, pokemon, this.effect);
    }

    const left = Math.max(1, Math.floor(stacks / 2));
    if (left === stacks) return;
    this.effectState.stacks = left;

    this.add("-sidestart", side, this.effect.name, left);
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
