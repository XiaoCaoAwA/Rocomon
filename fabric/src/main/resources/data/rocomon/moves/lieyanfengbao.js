{
  name: "Lieyanfengbao",

  desc: "烈焰风暴（洛克王国）：造成魔伤，敌方获得6层灼烧。",
  shortDesc: "造成魔伤，敌方获得6层灼烧。",

  accuracy: true,
  basePower: 75,
  category: "Special",
  pp: 15,
  priority: 0,

  rocoEnergy: 4,
  rocoBattleSide: "both",
  rocoSkill: "skill_000400",

  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocofire",

  rocoMark: "burnmark",
  rocoMarkStacks: 6,
  onHit(target, source, move) {
    if (!target || !target.side || !target.hp) return;
    target.side.addSideCondition("burnmark", source, move);
  },
}
