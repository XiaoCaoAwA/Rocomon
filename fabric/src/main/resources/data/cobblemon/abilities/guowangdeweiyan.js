{
  name: "Guowangdeweiyan",

  num: -20261004,
  rating: 4,
  desc: [
    "\"King\"'s Majesty (Roco Kingdom, skill_000211): moves whose energy cost is exactly 1 get",
    "+50% power. The race-quality half of the sentence lives in the species' base stats, not here.",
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
    if (!this.effect.rocoOn(attacker)) return;
    if ((move.id || "") === "jueneng") return;
    const battle = attacker.battle || this.battle;
    const energy = battle.dex.conditions.get("rocoenergy");
    if (!energy.exists) return;
    if (energy.getMoveEnergyCost(battle, attacker, move) !== 1) return;
    return this.chainModify(1.5, 1);
  },
}
