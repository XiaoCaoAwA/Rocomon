{
  name: "Fengchuixue",

  desc: "风吹雪（洛克王国）：造成魔伤，自己回复1能量。",
  shortDesc: "造成魔伤，自己回复1能量。",

  accuracy: true,
  basePower: 30,
  category: "Special",
  pp: 15,
  priority: 0,

  rocoEnergy: 0,
  rocoBattleSide: "both",
  rocoSkill: "skill_000529",

  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocoice",

  rocoFx: {energy: 1},
  onHit(target, source, move) {
    const battle = source.battle;
    const fx = battle.dex.conditions.get("rocofx");
    if (fx.exists && fx.apply) fx.apply(battle, source, target, move, "self");
  },
}
