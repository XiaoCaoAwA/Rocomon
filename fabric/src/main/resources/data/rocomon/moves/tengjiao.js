{
  name: "Tengjiao",

  desc: "藤绞（洛克王国）：造成物伤，自己回复5能量。",
  shortDesc: "造成物伤，自己回复5能量。",

  accuracy: true,
  basePower: 80,
  category: "Physical",
  pp: 15,
  priority: 0,

  rocoEnergy: 4,
  rocoBattleSide: "both",
  rocoSkill: "skill_000342",

  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocograss",

  rocoFx: {energy: 5},
  onHit(target, source, move) {
    const battle = source.battle;
    const fx = battle.dex.conditions.get("rocofx");
    if (fx.exists && fx.apply) fx.apply(battle, source, target, move, "self");
  },
}
