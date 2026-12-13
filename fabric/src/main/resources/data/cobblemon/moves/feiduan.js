{
  name: "Feiduan",

  desc: "飞断（洛克王国）：造成物伤，己方队伍获得1次奉献：威力+20。",
  shortDesc: "造成物伤，己方队伍获得1次奉献：威力+20。",

  accuracy: true,
  basePower: 20,
  category: "Physical",
  pp: 15,
  priority: 0,

  rocoEnergy: 1,
  rocoBattleSide: "both",
  rocoSkill: "skill_000633",

  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocobug",

  rocoFx: {fengxian: true},

  rocoFengxian: "power",
  rocoFengxianTimes: 1,
  onHit(target, source, move) {
    const battle = source.battle;
    const fx = battle.dex.conditions.get("rocofx");
    if (fx.exists && fx.apply) fx.apply(battle, source, target, move, "self");
  },
}
