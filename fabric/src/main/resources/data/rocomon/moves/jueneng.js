{
  name: "Jueneng",
  rating: 2,
  desc: "Fixed status move outside the four equipped moves. Can trigger status counters. Restores 5 energy by the next turn.",
  shortDesc: "Fixed status move. Restore 5 energy by the next turn.",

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
