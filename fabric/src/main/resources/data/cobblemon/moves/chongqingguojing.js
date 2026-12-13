{
  name: "Chongqingguojing",

  desc: "虫群过境（洛克王国）：造成物伤，2连击。己方队伍获得1次奉献：获得连击数+1。",
  shortDesc: "造成物伤，2连击。己方队伍获得1次奉献：获得连击数+1。",

  accuracy: true,
  basePower: 30,
  category: "Physical",
  pp: 15,
  priority: 0,

  multihit: 2,

  rocoEnergy: 3,
  rocoBattleSide: "both",
  rocoSkill: "skill_000634",

  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocobug",

  rocoFx: {fengxian: true},

  rocoFengxian: "combo",
  rocoFengxianTimes: 1,
  onHit(target, source, move) {
    const battle = source.battle;
    const fx = battle.dex.conditions.get("rocofx");
    if (fx.exists && fx.apply) fx.apply(battle, source, target, move, "self");
  },
}
