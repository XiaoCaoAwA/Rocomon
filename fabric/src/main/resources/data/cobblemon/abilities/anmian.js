{
  name: "Anmian",

  num: -20261013,
  rating: 4,
  desc: [
    "Anmian (Roco Kingdom, skill_000190): if the kingdom is in night-time when this Pokemon enters",
    "the battle, every move it carries costs 2 more energy, and at the end of each turn it recovers",
    "5% of its max HP and 1 energy.",
    "「入夜」is a world fact the Showdown realm cannot see, so Java pushes it over the same bridge",
    "that carries the battle-system switch; this file only asks rocoenergy.rocoNight().",
    "With the Roco battle system OFF the energy halves (the +2 and the +1) do not exist, so the",
    "night-gated heal is all that remains — see rocoNativeDesc / the .native.desc key.",
  ],
  shortDesc: "If it is night when this Pokemon enters the battle: all its moves cost +2 energy, and it recovers 5% max HP and 1 energy at the end of each turn.",
  rocoBattleSide: "roco",
  rocoNativeDesc: true,

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  onSwitchIn(pokemon) {
    const battle = pokemon.battle || this.battle;
    pokemon.m.rocoNightAtEntry = this.effect.night(battle);

    if (pokemon && pokemon.m.rocoNightAtEntry) {
      this.add("-ability", pokemon, "特性发动了");
    }
  },

  night(battle) {
    if (!battle || !battle.dex) return false;
    const env = battle.dex.conditions.get("rocoenergy");
    return !!(env && env.exists && typeof env.rocoNight === "function" && env.rocoNight());
  },

  rocoOn(pokemon) {
    const battle = pokemon && pokemon.battle;
    if (!battle) return true;
    const gateNow = battle.dex.conditions.get("rocoenergy");
    return true;
  },

  rocoModifyMoveCost(battle, pokemon, move, cost) {
    if (!move || (move.id || "") === "jueneng") return cost;
    if (!this.rocoOn(pokemon)) return cost;
    if (!pokemon.m.rocoNightAtEntry) return cost;
    return cost + 2;
  },

  onResidual(pokemon) {
    if (!pokemon.hp) return;
    if (!pokemon.m.rocoNightAtEntry) return;

    const amount = Math.floor(pokemon.maxhp * 0.05);
    if (amount > 0) this.heal(amount, pokemon, pokemon, this.effect);
    if (!this.effect.rocoOn(pokemon)) return;
    const battle = pokemon.battle || this.battle;
    const energy = battle.dex.conditions.get("rocoenergy");
    if (!energy.exists || typeof energy.addEnergy !== "function") return;
    energy.addEnergy(battle, pokemon, 1);
  },
}
