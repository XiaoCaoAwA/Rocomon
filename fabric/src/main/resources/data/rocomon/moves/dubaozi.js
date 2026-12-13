{
  name: "Dubaozi",

  desc: "毒孢子（洛克王国）：敌方获得5层中毒。",
  shortDesc: "敌方获得5层中毒。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 3,
  rocoBattleSide: "both",
  rocoSkill: "skill_000614",

  ignoreImmunity: true,
  flags: {},
  target: "normal",
  type: "rocopoison",

  rocoMark: "poisonmark",
  rocoMarkStacks: 5,
  onHit(target, source, move) {
    if (!target || !target.side || !target.hp) return;
    target.side.addSideCondition("poisonmark", source, move);
  },
}
