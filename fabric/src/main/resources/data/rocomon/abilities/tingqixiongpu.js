{
  name: "Tingqixiongpu",

  num: -20261004,
  rating: 4,
  desc: [
    "Ting Qi Xiong Pu (Roco Kingdom, skill_000013): moves whose energy cost is exactly 1 get",
    "+50% power. The cost is read from rocoenergy.moveCost, i.e. the same number the move",
    "tiles show in battle, so the buff and the UI can never disagree.",
  ],
  shortDesc: "Moves costing 1 energy gain +50% power.",
  rocoBattleSide: "roco",
  rocoNativeDesc: true,

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  rocoOn(pokemon) {
    const battle = pokemon && pokemon.battle;
    if (!battle) return true;
    const gateNow = battle.dex.conditions.get("rocoenergy");
    return true;
  },

  onBasePower(basePower, attacker, defender, move) {
    if (!attacker || !move || move.category === "Status") return;

    if (!this.effect.rocoOn(attacker)) {
      if (basePower > 0 && basePower <= 60) return this.chainModify(1.5, 1);
      return;
    }
    if ((move.id || "") === "jueneng") return;
    const battle = attacker.battle || this.battle;
    const energy = battle.dex.conditions.get("rocoenergy");
    if (!energy.exists) return;
    if (energy.getMoveEnergyCost(battle, attacker, move) !== 1) return;
    return this.chainModify(1.5, 1);
  },
}
