{
  name: "Liuxuesheng",

  num: -20261004,
  rating: 4,
  desc: "All skills cost 2 more energy. The Roco learnset includes every offensive skill stone.",
  shortDesc: "全技能能耗+2，可学习全部攻击技能石。",
  rocoBattleSide: "roco",
  rocoNativeDesc: true,

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  rocoOn(pokemon) {
    return pokemon?.battle?.__gbRocoEnabled !== false;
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
