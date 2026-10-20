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
  /* 独立技能栏：不占普通 PP，能耗 0 */
  rocoEnergy: 0,
  rocoBattleSide: "both",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
  isJueneng: true,

  onTry(source) {
    const battle = source.battle;
    const cond = battle.dex.conditions.get("rocoenergy");
    if (cond.exists && cond.installBothSides) {
      cond.installBothSides(battle, source);
    }
  },

  /* 下一回合 +5：先记成待回复，回合结束（onSideResidual）入账 */
  onHit(target, source, move) {
    const battle = source.battle;
    const cond = battle.dex.conditions.get("rocoenergy");
    if (cond.exists && cond.addPending) cond.addPending(battle, source, 5);
    return true;
  },
}
