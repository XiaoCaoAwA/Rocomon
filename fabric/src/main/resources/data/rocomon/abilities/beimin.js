{
  name: "Beimin",

  num: -20261004,
  rating: 4,
  desc: [
    "Compassion (Roco Kingdom, skill_000059): for each fainted ally in this side's party,",
    "this Pokemon's Attack and Special Attack are raised by 30% (additive per fainted,",
    "the same linear scale the rest of the port uses for +N% effects).",
    "Cobblemon system: instead, each fainted ally raises this Pokemon's Attack and Special Attack",
    "by one stage (native boost ladder, +1 stage = x1.5); the count is recomputed on entry.",
  ],
  shortDesc: "Roco system: +30% Atk/SpA per fainted ally in the party. Cobblemon system: +1 stage to own Atk/SpA per fainted ally, recomputed when this Pokemon enters the field.",
  rocoBattleSide: "both",
  rocoNativeDesc: true,

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  rocoOn(pokemon) {
    const battle = pokemon && pokemon.battle;
    if (!battle) return true;
    const gateNow = battle.dex.conditions.get("rocoenergy");
    return true;
  },

  faintedAllyCount(pokemon) {
    const list = (pokemon.side && pokemon.side.pokemon) || [];
    let n = 0;
    for (const p of list) if (p && p.fainted) n++;
    return n;
  },

  onSwitchIn(pokemon) {
    if (this.effect.rocoOn(pokemon)) return;
    const n = this.effect.faintedAllyCount(pokemon);
    if (n <= 0) return;
    this.boost({ atk: n, spa: n }, pokemon, pokemon, this.effect);
  },

  onModifyAtk(atk, pokemon) {
    if (!this.effect.rocoOn(pokemon)) return;
    const n = this.effect.faintedAllyCount(pokemon);
    if (n <= 0) return;
    return this.chainModify(10 + 3 * n, 10);
  },
  onModifySpA(spa, pokemon) {
    if (!this.effect.rocoOn(pokemon)) return;
    const n = this.effect.faintedAllyCount(pokemon);
    if (n <= 0) return;
    return this.chainModify(10 + 3 * n, 10);
  },
}
