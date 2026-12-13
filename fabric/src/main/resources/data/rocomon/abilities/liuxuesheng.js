{
  name: "Liuxuesheng",

  num: -20261004,
  rating: 4,
  desc: [
    "Exchange Student (Roco Kingdom, skill_000149): with the Roco battle system ON, every move this",
    "Pokemon carries costs 2 more energy. With it OFF the same ability reads",
    "「出场时，自己的速度降低20%」 instead — one ability, two sentences,",
    "both chosen by the single 洛克王国对战系统 switch. The second half of the wiki sentence",
    "(\"can learn every offensive skill stone\") is carried by the species learnset instead",
    "(see the note at the bottom), not by this ability.",
  ],
  shortDesc: "Roco system: all moves cost +2 energy. Cobblemon system: speed is multiplied by 0.8 while it is on the field.",
  rocoBattleSide: "roco",
  rocoNativeDesc: true,

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  rocoOn(pokemon) {
    const battle = pokemon && pokemon.battle;
    if (!battle) return true;
    const gateNow = battle.dex.conditions.get("rocoenergy");
    return true;
  },

  rocoModifyMoveCost(battle, pokemon, move, cost) {
    if (!move || (move.id || "") === "jueneng") return cost;
    if (!this.rocoOn(pokemon)) return cost;
    return cost + 2;
  },

  onModifySpe(spe, pokemon) {
    if (!pokemon || this.effect.rocoOn(pokemon)) return;
    return this.chainModify(0.8, 1);
  },

}
