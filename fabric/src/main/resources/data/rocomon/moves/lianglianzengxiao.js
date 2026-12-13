{
  name: "Lianglianzengxiao",

  desc: "力量增效（洛克王国）：自己获得物攻+100%。",
  shortDesc: "自己获得物攻+100%。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 1,
  rocoBattleSide: "both",
  rocoSkill: "skill_000271",

  ignoreImmunity: true,
  flags: {},
  target: "self",
  type: "roconormal",

  rocoFx: {boost: {atk: 10}},
  onHit(target, source, move) {
    const battle = source.battle;
    const fx = battle.dex.conditions.get("rocofx");
    if (fx.exists && fx.apply) fx.apply(battle, source, target, move, "self");
  },
}
