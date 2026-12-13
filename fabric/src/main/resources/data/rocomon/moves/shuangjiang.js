{
  name: "Shuangjiang",

  desc: "霜降（洛克王国）：敌方获得4层冻结。",
  shortDesc: "敌方获得4层冻结。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 1,
  rocoBattleSide: "both",
  rocoSkill: "skill_000535",

  ignoreImmunity: true,
  flags: {},
  target: "normal",
  type: "rocoice",

  rocoMark: "freezemark",
  rocoMarkStacks: 4,
  onHit(target, source, move) {
    if (!target || !target.side || !target.hp) return;
    target.side.addSideCondition("freezemark", source, move);
  },
}
