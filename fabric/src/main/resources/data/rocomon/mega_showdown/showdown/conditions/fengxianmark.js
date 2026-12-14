{
  name: "Fengxian Mark",

  effectType: "SideCondition",

  rocoLedger: true,

  fxKeys: ["lifesteal", "power", "poison", "cost", "combo"],

  fxMax: 99,

  fxCoef: { lifesteal: 10, power: 20, poison: 2, cost: -2, combo: 1 },

  offerRandom(battle, user, move, count) {
    const rules = battle.dex.conditions.get("rocoacademy");
    for (let i = 0; i < count; i++) rules.offer(user,move,battle.sample(this.fxKeys));
  },

  onAfterMoveSecondarySelf(user, target, move) {
    if (!this.__gbRocoEnabled || !target?.hp || target.side === user.side || !move?.rocoFengxianUser || !move.totalDamage) return;
    const n = this.effect.fxBonus(this,user,"poison");
    if (n) this.dex.conditions.get("rocoacademy").grant(this,user,target,move,"poisonmark",n);
  },

  fxOf(state) {
    if (!state.fx) state.fx = { lifesteal: 0, power: 0, poison: 0, cost: 0, combo: 0 };
    return state.fx;
  },

  fxWish(sourceEffect) {
    const n = sourceEffect && sourceEffect.rocoFengxianTimes;
    return typeof n === "number" && n > 0 ? n : 1;
  },

  fxTotal(sourceEffect, current) {
    return Math.min(this.fxMax, (current || 0) + this.fxWish(sourceEffect));
  },

  fxAdd(state, sourceEffect, points) {
    const bag = this.fxOf(state);
    const key = sourceEffect && sourceEffect.rocoFengxian;
    if (!key || this.fxKeys.indexOf(key) < 0) return bag;
    bag[key] += points;
    return bag;
  },

  fxBonus(battle, pokemon, key) {
    if (!pokemon || !pokemon.side || !pokemon.side.sideConditions) return 0;
    const state = pokemon.side.sideConditions.fengxianmark;
    if (!state || !state.fx) return 0;
    return (state.fx[key] || 0) * ((this.fxCoef || {})[key] || 0);
  },

  rocoModifyMoveCost(battle, pokemon, move, cost) {
    if (!move || !move.rocoFengxianUser || !pokemon || !pokemon.side) return cost;
    return cost + this.fxBonus(battle, pokemon, "cost");
  },

  rocoCostFloorZero: true,

  fxRiseNote(side, gained) {
    if (!side || !side.pokemon || !gained) return 0;
    let touched = 0;
    for (const mon of side.pokemon) {
      if (!mon || !mon.moveSlots) continue;
      for (const s of mon.moveSlots) {
        if (!s) continue;
        const mv = side.battle.dex.moves.get(s.id);
        const rise = mv && mv.rocoFengxianRise;
        if (!rise) continue;
        const own = s.rocoSlotState || mon.m;
        if (!own.fxRise) own.fxRise = {};
        own.fxRise[s.id] = (own.fxRise[s.id] || 0) + rise * gained;
        touched++;
      }
    }
    return touched;
  },

  emitLedger(side, total) {

    side.battle.add("-rocofx", side.id, total, this.fxMax);
  },

  onSideStart(side, source, sourceEffect) {

    const gateNow = side.battle.dex.conditions.get("rocoenergy");

    const total = this.effect.fxTotal(sourceEffect, 0);
    this.effectState.stacks = total;
    this.effect.fxAdd(this.effectState, sourceEffect, total);
    this.effect.fxRiseNote(side, total);
    this.add("-sidestart", side, this.effect.name, total);

    this.effect.emitLedger(side, total);
  },

  onSideRestart(side, source, sourceEffect) {

    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    const before = this.effectState.stacks || 0;
    if (before >= this.effect.fxMax) return false;
    const total = this.effect.fxTotal(sourceEffect, before);
    this.effectState.stacks = total;
    this.effect.fxAdd(this.effectState, sourceEffect, total - before);
    this.effect.fxRiseNote(side, total - before);
    this.add("-sidestart", side, this.effect.name, total);
    this.effect.emitLedger(side, total);
    return true;
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
    this.effect.emitLedger(side, 0);
  },
}
