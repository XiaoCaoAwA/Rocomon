{
  name: "Kunfu",

  desc: "捆缚（洛克王国）：敌方获得2层中毒，获得1次奉献：敌方获得2层中毒。",
  shortDesc: "敌方获得2层中毒，获得1次奉献：敌方获得2层中毒。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 2,
  rocoBattleSide: "both",
  rocoSkill: "skill_000639",

  ignoreImmunity: true,
  flags: {},
  target: "normal",
  type: "rocobug",

  rocoFx: {fengxian: true},

  rocoFengxian: "poison",
  rocoFengxianTimes: 1,
  rocoMark: "poisonmark",
  rocoMarkStacks: 2,
  onHit(target, source, move) {
    const battle = source.battle;
    const fx = battle.dex.conditions.get("rocofx");

    if (target && target.side && target.hp)
      target.side.addSideCondition("poisonmark", source, move);
    if (fx.exists && fx.apply) fx.apply(battle, source, target, move, "self");
  },
}
