{
  name: "Gouhun",

  desc: "勾魂（洛克王国）：偷取敌方3能量。",
  shortDesc: "偷取敌方3能量。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 1,
  rocoBattleSide: "both",
  rocoSkill: "skill_000756",

  ignoreImmunity: true,
  flags: {},
  target: "normal",
  type: "rocoghost",

  rocoFx: {steal: 3},
  onHit(target, source, move) {
    const battle = source.battle;
    const fx = battle.dex.conditions.get("rocofx");
    if (fx.exists && fx.apply) fx.apply(battle, source, target, move, "self");
  },
}
