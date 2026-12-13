{
  name: "Mangning",

  num: -20261004,
  rating: 4,
  desc: [
    "Blind Twist (Roco Kingdom, skill_000085): at the start of each turn this Pokemon's move",
    "order is shuffled (聚能 / Jueneng never moves), and whichever skill sits in slot 4 costs",
    "4 less energy (clamped back into the 1..8 band by rocoenergy, so nothing goes free).",
  ],
  shortDesc: "Roco system: shuffles this Pokemon's move order each turn, slot 4 costs 4 less energy. Cobblemon system: +10% speed.",
  rocoBattleSide: "roco",
  rocoNativeDesc: true,

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  rocoOn(pokemon) {
    const battle = pokemon && pokemon.battle;
    if (!battle) return true;
    const gateNow = battle.dex.conditions.get("rocoenergy");
    return true;
  },

  onModifySpe(spe, pokemon) {
    if (!pokemon || this.effect.rocoOn(pokemon)) return;

    return this.chainModify(1.1, 1);
  },

  onBeforeTurn(pokemon) {
    if (!this.effect.rocoOn(pokemon)) return;
    this.effect.shuffleSlots(pokemon);
  },

  shuffleSlots(pokemon) {
    const battle = pokemon.battle;
    if (!battle || !pokemon.moveSlots) return;
    const idx = [];
    for (let i = 0; i < pokemon.moveSlots.length; i++) {
      const s = pokemon.moveSlots[i];
      if (s && s.id !== "jueneng") idx.push(i);
    }
    if (idx.length < 2) return;

    for (let k = idx.length - 1; k > 0; k--) {
      const j = Math.floor(battle.random(idx.length));
      const a = idx[k], c = idx[j];
      const t = pokemon.moveSlots[a];
      pokemon.moveSlots[a] = pokemon.moveSlots[c];
      pokemon.moveSlots[c] = t;

      if (pokemon.baseMoveSlots && pokemon.baseMoveSlots.length > c) {
        const u = pokemon.baseMoveSlots[a];
        pokemon.baseMoveSlots[a] = pokemon.baseMoveSlots[c];
        pokemon.baseMoveSlots[c] = u;
      }
    }
  },

  rocoModifyMoveCost(battle, pokemon, move, cost) {
    if (!pokemon || !pokemon.moveSlots || !move) return cost;
    if (!this.rocoOn(pokemon)) return cost;
    if ((move.id || "") === "jueneng") return cost;

    const order = pokemon.moveSlots.filter((s) => s && s.id !== "jueneng").map((s) => s.id);
    if (order.indexOf(move.id) !== 3) return cost;

    return Math.max(1, cost - 4);
  },
}
