{
  name: "Daowang",

  num: -20261004,
  rating: 4,
  desc: [
    "Mourning (Roco Kingdom, skill_000231): for each fainted Pokemon on EITHER side's party,",
    "this Pokemon's Attack and Special Attack are raised by 30% (additive per fainted).",
  ],
  shortDesc: "+30% Atk/SpA per fainted Pokemon on both sides.",
  rocoBattleSide: "both",

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  faintedBothCount(pokemon) {
    const battle = pokemon.battle;
    if (!battle || !battle.sides) return 0;
    let n = 0;
    for (const side of battle.sides) {
      for (const p of (side.pokemon || [])) if (p && p.fainted) n++;
    }
    return n;
  },

  onModifyAtk(atk, pokemon) {
    const n = this.effect.faintedBothCount(pokemon);
    if (n <= 0) return;
    return this.chainModify(10 + 3 * n, 10);
  },
  onModifySpA(spa, pokemon) {
    const n = this.effect.faintedBothCount(pokemon);
    if (n <= 0) return;
    return this.chainModify(10 + 3 * n, 10);
  },
}
