{
  name: "Tanlan",

  desc: "贪婪（洛克王国）：自己获得100%吸血。",
  shortDesc: "自己获得100%吸血。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 2,
  rocoBattleSide: "both",
  rocoSkill: "skill_000775",

  ignoreImmunity: true,
  flags: {},
  target: "self",
  type: "rocodark",

  rocoFx: {drain: 100},
  onHit(target, source, move) {
    const battle = source.battle;
    const fx = battle.dex.conditions.get("rocofx");
    if (fx.exists && fx.apply) fx.apply(battle, source, target, move, "self");
  },
}
