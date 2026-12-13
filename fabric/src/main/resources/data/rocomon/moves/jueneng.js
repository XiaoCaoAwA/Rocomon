{
  name: "Jueneng",
  rating: 2,
  desc: "Charge energy. This turn is spent charging; at the start of your next turn, recover 5 energy. Every Pokemon has this in its own skill slot. Usable even at 0 energy.",
  shortDesc: "Spend the turn; next turn +5 energy. Always available.",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 9999,
  priority: 0,
  flags: {},
  target: "self",
  type: "Normal",
  noPPBoosts: true,

  rocoEnergy: 0,
  rocoBattleSide: "both",
  isJueneng: true,

  onTry(source) {
    const battle = source.battle;
    const cond = battle.dex.conditions.get("rocoenergy");
    if (cond.exists && cond.installBothSides) {
      cond.installBothSides(battle, source);
    }
  },

  onHit(target, source, move) {
    const battle = source.battle;
    const cond = battle.dex.conditions.get("rocoenergy");
    if (cond.exists && cond.addPending) cond.addPending(battle, source, 5);
    return true;
  },
}
