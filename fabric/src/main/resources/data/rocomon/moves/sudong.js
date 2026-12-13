{
  name: "Sudong",

  desc: "速冻（洛克王国）：敌方获得2层减速印记。",
  shortDesc: "敌方获得2层减速印记。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 4,
  rocoBattleSide: "both",
  rocoSkill: "skill_000551",

  ignoreImmunity: true,
  flags: {},
  target: "normal",
  type: "rocoice",

  rocoMark: "slowingmark",
  rocoMarkStacks: 2,
  onHit(target, source, move) {
    if (!target || !target.side || !target.hp) return;
    target.side.addSideCondition("slowingmark", source, move);
  },
}
