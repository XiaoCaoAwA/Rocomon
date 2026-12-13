{
  name: "Jiamei",

  desc: "假寐（洛克王国）：自己回复2能量，己方队伍获得1次奉献：能耗-2。",
  shortDesc: "自己回复2能量，己方队伍获得1次奉献：能耗-2。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 2,
  rocoBattleSide: "both",
  rocoSkill: "skill_000640",

  ignoreImmunity: true,
  flags: {},
  target: "self",
  type: "rocobug",

  rocoFx: {energy: 2, fengxian: true},

  rocoFengxian: "cost",
  rocoFengxianTimes: 1,
  onHit(target, source, move) {
    const battle = source.battle;
    const fx = battle.dex.conditions.get("rocofx");
    if (fx.exists && fx.apply) fx.apply(battle, source, target, move, "self");
  },
}
