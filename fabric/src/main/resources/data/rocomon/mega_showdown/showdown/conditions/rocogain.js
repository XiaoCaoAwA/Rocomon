{
  name: "Roco Gain",

  effectType: "SideCondition",

  getDrain(pokemon) {
    return pokemon.m.rocoDrain || 0;
  },

  setDrain(battle, pokemon, pct) {
    pokemon.m.rocoDrain = Math.min(990,Math.max(0, pct));
  },

  getDrainOnce(pokemon) {
    return pokemon.m.rocoDrainOnce || 0;
  },

  addDrainOnce(battle, pokemon, pct) {
    pokemon.m.rocoDrainOnce = this.getDrainOnce(pokemon) + Math.max(0, pct);
  },

  onAfterMoveSecondarySelf(source, target, move) {
    if (!source || !move || move.category === "Status") return;
    /* Passive healing belongs to the ability, never to transferable stacks. */
    const passive = this.__gbRocoEnabled && source.hasAbility("keqiu") ? 50 : 0;
    const drain = passive + this.effect.getDrain(source) + this.effect.getDrainOnce(source) + 10*(source.m.permanentStats?.drain || 0);
    source.m.rocoDrainOnce = 0;
    if (drain <= 0) return;
    const total = move.totalDamage || 0;
    if (total <= 0) return;
    const amount = Math.floor((total * drain) / 100);
    if (amount <= 0) return;

    this.heal(amount, source, source, move);
  },

  getCombo(pokemon) {
    return pokemon.m.rocoCombo || 0;
  },

  addCombo(battle, pokemon, n) {
    pokemon.m.rocoCombo = Math.max(-99,Math.min(99,this.getCombo(pokemon) + n));
  },

  getMoveCombo(pokemon, moveid, roll) {
    return ((roll || pokemon.m).rocoMoveCombo || {})[moveid] || 0;
  },

  addMoveCombo(battle, pokemon, moveid, n, roll) {
    const own = roll || pokemon.m;
    if (!own.rocoMoveCombo) own.rocoMoveCombo = {};
    own.rocoMoveCombo[moveid] = this.getMoveCombo(pokemon, moveid, roll) + n;
  },

  doubleComboBuffs(pokemon) {
    /* Only visible positive combo stacks. Do not multiply a move's own
       hits, a ledger bonus, a fixed combo count, or negative modifiers. */
    if (pokemon.m.rocoCombo > 0) pokemon.m.rocoCombo = Math.min(99, pokemon.m.rocoCombo * 2);
    const permanent = pokemon.m.permanentStats;
    if (permanent?.combo > 0) permanent.combo = Math.min(99, permanent.combo * 2);
  },

  fixedCombo(battle) {
    for (const side of battle.sides) {
      for (const p of side.active) {
        if (p && p.hp && p.m.rocoComboFixed) return p.m.rocoComboFixed;
      }
    }
    return 0;
  },

  fengxianCombo(battle, pokemon, move) {
    if (!move || !move.rocoFengxianUser || !pokemon) return 0;
    const fx = battle.dex.conditions.get("fengxianmark");
    return fx.exists && fx.fxBonus ? fx.fxBonus(battle, pokemon, "combo") : 0;
  },

  onModifyMove(move, pokemon) {
    if (!move || typeof move.multihit !== "number") return;

    const fixed = this.effect.fixedCombo(pokemon.battle);
    if (fixed > 0) {
      move.multihit = fixed;
      return;
    }
    const hits = move.multihit + this.effect.getCombo(pokemon) + (pokemon.m.permanentStats?.combo || 0) + this.effect.getMoveCombo(pokemon, move.id, move.rocoSlotState);

    move.multihit = Math.max(1, hits + this.effect.fengxianCombo(pokemon.battle, pokemon, move));
  },

  onSwitchOut(pokemon) {
    pokemon.m.rocoDrain = 0;
    pokemon.m.rocoDrainOnce = 0;
    pokemon.m.rocoCombo = 0;
  },

  installBothSides(battle, source) {
    for (const side of battle.sides) {
      if (!side || side.sideConditions.rocogain) continue;
      side.addSideCondition("rocogain", source);
    }
  },

}
