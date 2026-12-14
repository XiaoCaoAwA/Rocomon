{
  name: "Tongdian",

  desc: "通电（洛克王国）：造成物伤，敌方获得1层引电。",
  shortDesc: "造成物伤，敌方获得1层引电。",

  accuracy: true,
  basePower: 85,
  category: "Physical",
  pp: 15,
  priority: 0,

  rocoEnergy: 3,
  rocoBattleSide: "both",
  rocoSkill: "skill_000606",

  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocoelectric",

  sideCondition: "indictmark",
  rocoMark: "indictmark",
}
