{
  name: "Mangning",

  num: -20261004,
  rating: 4,
  desc: [
    "Blind Twist (Roco Kingdom, skill_000085): at the start of each turn this Pokemon's move",
    "order is shuffled (聚能 / Jueneng never moves), and whichever skill sits in slot 4 costs",
    "4 less energy.",
  ],
  shortDesc: "Roco system: shuffles this Pokemon's move order each turn, slot 4 costs 4 less energy. Cobblemon system: +10% speed.",
  rocoBattleSide: "roco",
  rocoNativeDesc: true,

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  rocoOn(pokemon) {
    return pokemon?.battle?.__gbRocoEnabled !== false;
  },

  onModifySpe(spe, pokemon) {
    if (!pokemon || this.effect.rocoOn(pokemon)) return;

    return this.chainModify(1.1, 1);
  },

  /* Shuffle in rocodrive before sending the menu, never after a player has chosen. */
  rocoModifyMoveCost(battle, pokemon, move, cost) {
    if (!pokemon || !pokemon.moveSlots || !move) return cost;
    if (!this.rocoOn(pokemon)) return cost;
    if ((move.id || "") === "jueneng") return cost;

    const order = pokemon.moveSlots.filter((s) => s && s.id !== "jueneng").map((s) => s.id);
    if (order.indexOf(move.id) !== 3) return cost;

    return Math.max(0, cost - 4);
  },
}
