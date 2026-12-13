{
  name: "Chongjian",

  desc: "虫茧（洛克王国）：自己回复20%生命，己方队伍获得1次奉献：获得10%吸血。",
  shortDesc: "自己回复20%生命，己方队伍获得1次奉献：获得10%吸血。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 1,
  rocoBattleSide: "both",
  rocoSkill: "skill_000641",

  ignoreImmunity: true,
  flags: {},
  target: "self",
  type: "rocobug",

  rocoFx: {heal: 20, fengxian: true},

  rocoFengxian: "lifesteal",
  rocoFengxianTimes: 1,
  onHit(target, source, move) {
    const battle = source.battle;
    const fx = battle.dex.conditions.get("rocofx");
    if (fx.exists && fx.apply) fx.apply(battle, source, target, move, "self");
  },
}
