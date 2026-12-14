{
  name: "Huadie",
  num: -20260921,
  rating: 4,
  desc: "化茧 (Roco Kingdom): when damage would knock this Pokemon out, it gains 1 stack of Menghua and takes no damage from that hit. Each stack reverts it one evolution stage immediately, its stats dropping with it. Triggers at most twice per battle, and never if this Pokemon has no previous evolution.",
  shortDesc: "Nullifies a lethal hit and reverts one evolution stage (Menghua stack in the Roco system). Max 2 per battle.",
  rocoBattleSide: "both",
  rocoNativeDesc: true,

  flags: {
    failroleplay: 1,
    noreceiver: 1,
    noentrain: 1,
    notrace: 1,
    failskillswap: 1,
    cantsuppress: 1,
    breakable: 1,
  },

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

  huadieRevert(battle, pokemon, stages) {
    let reverted = 0;
    while (reverted < stages) {
      const prevo = this.huadiePrevo(battle, pokemon);
      if (!prevo) break;
      pokemon.formeChange(prevo.name, battle.effect, false);
      this.huadieReshape(battle, pokemon);
      reverted++;
    }
    return reverted;
  },

  huadieMenghua(battle, pokemon, stacks) {

    const side = pokemon.side;
    if (!side.sideConditions.menghua) {
      side.addSideCondition("menghua", pokemon, battle.effect);
      return;
    }

    side.sideConditions.menghua.stacks = stacks;
    battle.add("-sidestart", side, battle.dex.conditions.get("menghua").name, stacks);
  },

  onDamagePriority: -100,

  rocoOn(pokemon) {
    return pokemon?.battle?.__gbRocoEnabled !== false || pokemon?.battle?.__gbModeEffects?.fallbackAbilities?.includes("huadie");
  },

  onDamage(damage, target, source, effect) {
    if (!target.hp || damage < target.hp || target.transformed) return;
    if (this.__gbRocoEnabled) {
      /* Charge usage to this holder, independent of the removable mark.
         Devolve immediately so the next hit sees the new stats and stage. */
      const mh = this.dex.conditions.get("menghua");
      if ((target.abilityState.huadieStacks || 0) >= 2 || !mh.huadiePrevo(this, target)) return;
      if (!mh.gain(this, target, {id:"huadie", rocoMarkStacks:1})) return;
      target.abilityState.huadieStacks = (target.abilityState.huadieStacks || 0) + 1;
      this.add("-activate", target, "ability: Huadie");
      return 0;
    }
    if (!effect || effect.effectType !== "Move") return;
    if ((target.abilityState.huadieStacks || 0) >= 2) return;
    if (!this.effect.huadiePrevo(this, target)) return;

    target.abilityState.huadieStacks = (target.abilityState.huadieStacks || 0) + 1;
    target.abilityState.huadiePending = (target.abilityState.huadiePending || 0) + 1;
    this.add("-activate", target, "ability: Huadie");

    return 0;
  },

  onSwitchIn(pokemon) {
    if (this.__gbRocoEnabled) return;
    const stacks = pokemon.abilityState.huadieStacks || 0;
    if (!stacks) return;

    if (pokemon.species.name === pokemon.baseSpecies.name) {
      this.effect.huadieRevert(this, pokemon, stacks);
    }
  },

  onUpdate(pokemon) {
    let pending = pokemon.abilityState.huadiePending;
    if (!pending) return;
    pokemon.abilityState.huadiePending = 0;
    if (!pokemon.hp || pokemon.transformed) return;

    this.effect.huadieRevert(this, pokemon, pending);

    if (this.effect.rocoOn(pokemon)) {
      this.effect.huadieMenghua(this, pokemon, pokemon.abilityState.huadieStacks || 1);
    }
  },
}
