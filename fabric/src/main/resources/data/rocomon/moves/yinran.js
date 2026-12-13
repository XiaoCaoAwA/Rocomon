{
  name: "Yinran",

  desc: "引燃（洛克王国）：敌方获得10层灼烧。",
  shortDesc: "敌方获得10层灼烧。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 2,
  rocoBattleSide: "both",
  rocoSkill: "skill_000387",

  ignoreImmunity: true,
  flags: {},
  target: "normal",
  type: "rocofire",

  rocoMark: "burnmark",
  rocoMarkStacks: 10,
  onHit(target, source, move) {
    if (!target || !target.side || !target.hp) return;
    target.side.addSideCondition("burnmark", source, move);
  },
}
