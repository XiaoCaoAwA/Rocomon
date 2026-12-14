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
    return side.active.every((p) => !p || !p.hp || this.isImmunePokemon(p));
  },

  freezeRatio(battle, target, stacks) {
    if (!target || !target.hp || !stacks || this.isImmunePokemon(target)) return 0;
    /* Freeze is an HP threshold, independent of Ice effectiveness. */
    return Math.min(this.markFreezeCap, this.markFreezePercent * stacks);
  },

  markStackTotal(sourceEffect, current) {
    const cap = this.markMaxStacks || 99;
    const want = (sourceEffect && sourceEffect.rocoMarkStacks) || this.markTakeoverStacks || 1;
    return Math.min(cap, (current || 0) + want);
  },

  askLanded(handler, side, source, markId, effect) {
    if (!source || !source.ability) return;

    const ab = side.battle.dex.abilities.get(source.ability);
    if (ab && ab.exists && typeof ab.rocoMarkLanded === "function") {
      ab.rocoMarkLanded(handler, side, source, markId, effect);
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
    const previous = this.effectState.stacks || 0;
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, 0);
    if (this.__gbRocoEnabled) this.dex.conditions.get("rocoacademy").applied(side,source,sourceEffect,this.effect.id,this.effectState.stacks - previous);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);

    if (!sourceEffect?.rocoMarkRestore) this.effect.askLanded(this, side, source, this.effect.id, sourceEffect);
    for (const target of side.active) this.effect.checkThreshold(this, target);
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

    if (!sourceEffect?.rocoMarkRestore) this.effect.askLanded(this, side, source, this.effect.id, sourceEffect);
    for (const target of side.active) this.effect.checkThreshold(this, target);
    return true;
  },

  /* A stack gain and a drop in HP are separate ways to cross the line.
     Resolve before any further hit, healing, switch or action can occur. */
  checkThreshold(battle, target) {
    if (!battle.__gbRocoEnabled || !target?.isActive || !target.hp || target.faintQueued ||
        target.m.rocoPollution?.turn === battle.turn) return;
    const state = target.side.sideConditions.freezemark;
    if (!state || state.checking === target) return;
    const ratio = this.freezeRatio(battle, target, state.stacks);
    if (!ratio || target.hp * 100 > target.maxhp * ratio) return;
    /* Damage may itself report another HP change (survival, devolution). */
    const previous = state.checking;
    state.checking = target;
    try {
      battle.singleEvent("FreezeCheck", this, state, target);
    } finally {
      state.checking = previous;
    }
  },

  onFreezeCheck(target) {
    this.damage(target.hp, target, target, this.effect);
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
