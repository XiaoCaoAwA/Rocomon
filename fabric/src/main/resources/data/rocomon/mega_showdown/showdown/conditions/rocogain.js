{
  name: "Roco Gain",

  effectType: "SideCondition",

  getDrain(pokemon) {
    return pokemon.m.rocoDrain || 0;
  },

  setDrain(battle, pokemon, pct) {
    pokemon.m.rocoDrain = Math.max(0, pct);
  },

  getDrainOnce(pokemon) {
    return pokemon.m.rocoDrainOnce || 0;
  },

  addDrainOnce(battle, pokemon, pct) {
    pokemon.m.rocoDrainOnce = this.getDrainOnce(pokemon) + Math.max(0, pct);
  },

  onAfterMoveSecondarySelf(source, target, move) {
    if (!source || !move || move.category === "Status") return;
    const drain = this.effect.getDrain(source) + this.effect.getDrainOnce(source);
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
    pokemon.m.rocoCombo = this.getCombo(pokemon) + n;
  },

  getMoveCombo(pokemon, moveid) {
    return (pokemon.m.rocoMoveCombo || {})[moveid] || 0;
  },

  addMoveCombo(battle, pokemon, moveid, n) {
    if (!pokemon.m.rocoMoveCombo) pokemon.m.rocoMoveCombo = {};
    pokemon.m.rocoMoveCombo[moveid] = this.getMoveCombo(pokemon, moveid) + n;
  },

  setComboDouble(pokemon) {
    pokemon.m.rocoComboDouble = true;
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
    let hits = move.multihit + this.effect.getCombo(pokemon) + this.effect.getMoveCombo(pokemon, move.id);
    if (pokemon.m.rocoComboDouble) {
      hits *= 2;
      pokemon.m.rocoComboDouble = false;
    }

    move.multihit = Math.max(1, hits + this.effect.fengxianCombo(pokemon.battle, pokemon, move));
  },

  onSwitchOut(pokemon) {
    pokemon.m.rocoDrain = 0;
    pokemon.m.rocoDrainOnce = 0;
    pokemon.m.rocoCombo = 0;
    pokemon.m.rocoComboDouble = false;
  },

  installBothSides(battle, source) {
    for (const side of battle.sides) {
      if (!side || side.sideConditions.rocogain) continue;
      side.addSideCondition("rocogain", source);
    }
  },

}
