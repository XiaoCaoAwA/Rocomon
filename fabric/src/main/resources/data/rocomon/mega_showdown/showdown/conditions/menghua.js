{
  name: "Menghua",

  markPolarity: "neutral",
  markKind: "debuff",

  effectType: "SideCondition",

  huadiePrevo(battle, pokemon) {

    const id = (pokemon.species.preevo || pokemon.species.prevo || "").split(":").pop();
    if (!id) return null;
    const prevo = battle.dex.species.get(id);
    return prevo.exists ? prevo : null;
  },

  huadieReshape(battle, pokemon) {

    const hpBefore = pokemon.hp;
    pokemon.baseMaxhp = Math.floor(
      Math.floor(
        2 * pokemon.species.baseStats["hp"] +
          pokemon.set.ivs["hp"] +
          Math.floor(pokemon.set.evs["hp"] / 4) +
          100
      ) *
        pokemon.level /
        100 +
        10
    );
    const maxhp = pokemon.volatiles["dynamax"] ? 2 * pokemon.baseMaxhp : pokemon.baseMaxhp;
    pokemon.maxhp = maxhp;
    if (pokemon.hp > maxhp) {
      pokemon.sethp(maxhp);
      battle.add("-damage", pokemon, pokemon.getHealth);
    }
    return hpBefore;
  },

  huadieApply(battle, pokemon) {
    const cond = battle.dex.conditions.get("menghua");
    const prevo = this.huadiePrevo(battle, pokemon);
    if (!prevo) return false;
    pokemon.abilityState.huadieStacks = (pokemon.abilityState.huadieStacks || 0) + 1;
    pokemon.formeChange(prevo.name, battle.effect || cond, false);
    this.huadieReshape(battle, pokemon);
    const side = pokemon.side;
    if (!side.sideConditions.menghua) {
      side.addSideCondition("menghua", pokemon, battle.effect || cond);
    } else {

      const data = side.sideConditions.menghua;
      data.stacks = (data.stacks || 1) + 1;
      battle.add("-sidestart", side, battle.dex.conditions.get("menghua").name, data.stacks);
    }
    return true;
  },

  markStackTotal(sourceEffect, current, side) {
    let cap = this.markMaxStacks || 99;

    const holder = side && side.active && side.active[0] && side.active[0].ability;
    if (holder) {
      const ab = side.battle.dex.abilities.get(holder);
      if (ab && ab.exists && ab.menghuaUnbounded && side.battle.__gbRocoSides && side.battle.__gbRocoSides[side.id] === true) cap = Infinity;
    }
    const want = (sourceEffect && sourceEffect.rocoMarkStacks) || this.markTakeoverStacks || 1;
    return Math.min(cap, (current || 0) + want);
  },

  gain(battle, pokemon, sourceEffect) {
    if (!pokemon || !pokemon.side) return;
    const side = pokemon.side;
    const current = pokemon.m.menghuaStacks || 0;
    const total = this.markStackTotal(sourceEffect, current, side);
    pokemon.m.menghuaStacks = total;
    battle.add("-sidestart", side, this.name, total);
  },

  onSideStart(side, source, sourceEffect) {

    const gateNow = side.battle.dex.conditions.get("rocoenergy");

    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, 0, side);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
