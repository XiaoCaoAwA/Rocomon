{
  name: "Menghua",

  markPolarity: "neutral",
  markKind: "debuff",

  effectType: "SideCondition",

  huadiePrevo(battle, pokemon) {

    /* These seasonal forms share registration with an evolved species,
       but have no lower stage of their own in Roco mode. */
    if (battle.__gbRocoEnabled && ["shuilingxueyingwawa","xueyingwawashuiling",
        "guoshilifangren","lifangrenguoshi"].includes(pokemon.species.id)) return null;
    const id = (pokemon.species.preevo || pokemon.species.prevo || "").split(":").pop();
    if (!id) return null;
    const prevo = battle.dex.species.get(id);
    return prevo.exists && prevo.id !== pokemon.species.id ? prevo : null;
  },

  unbounded(battle, pokemon) {
    if (!battle.__gbRocoEnabled || !pokemon?.ability || pokemon.ignoringAbility?.()) return false;
    const ability = battle.dex.abilities.get(pokemon.ability);
    return !!(ability.exists && ability.menghuaUnbounded);
  },

  canGain(battle, pokemon) {
    return !!(pokemon?.hp && (this.huadiePrevo(battle, pokemon) || this.unbounded(battle, pokemon)));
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
    if (battle.__gbRocoEnabled) return this.gain(battle, pokemon, battle.effect);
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
    if (battle.__gbRocoEnabled) {
      if (!this.canGain(battle, pokemon)) return false;
      if (side.active.length > 1) return this.applyStacks(battle, side, {}, pokemon, sourceEffect);
      return side.addSideCondition("menghua", pokemon, sourceEffect);
    }
    const current = pokemon.m.menghuaStacks || 0;
    const total = this.markStackTotal(sourceEffect, current, side);
    pokemon.m.menghuaStacks = total;
    battle.add("-sidestart", side, this.name, total);
  },

  applyStacks(battle, side, state, source, sourceEffect) {
    const target = source?.side === side && source.isActive ? source : side.active[0];
    if (!target?.hp) return false;
    const personal = side.active.length > 1;
    const restoring = sourceEffect?.rocoMarkRestore === true;
    const unlimited = this.unbounded(battle, target);
    const before = (personal ? target.m.rocoMenghua : state.stacks) || 0;
    const wanted = Math.max(1, Math.trunc(sourceEffect?.rocoMarkStacks || 1));
    let applied = 0;
    while (applied < wanted) {
      const previous = this.huadiePrevo(battle, target);
      if (!previous) break;
      if (!target.formeChange(previous.name, battle.effect, false) || target.species.id !== previous.id) break;
      this.huadieReshape(battle, target);
      applied++;
    }
    const gained = unlimited || restoring ? wanted : applied;
    if (!gained) return false;
    if (personal) {
      /* A teammate switching out must not park this holder's stacks. */
      if (!restoring) {
        target.m.rocoMenghua = before + gained;
        if (applied) target.m.rocoDevolved = true;
      }
      return true;
    }
    state.stacks = before + gained;
    state.logSlot = target.getSlot();
    if (applied && !restoring) state.devolved = true;
    battle.add("-sidestart", side, this.name, state.stacks);
    return true;
  },

  onSideStart(side, source, sourceEffect) {
    if (this.__gbRocoEnabled) {
      if (side.active.length > 1) return false;
      return this.effect.applyStacks(this, side, this.effectState, source, sourceEffect);
    }
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, 0, side);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
  },

  onSideRestart(side, source, sourceEffect) {
    if (!this.__gbRocoEnabled) return false;
    return this.effect.applyStacks(this, side, this.effectState, source, sourceEffect);
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
