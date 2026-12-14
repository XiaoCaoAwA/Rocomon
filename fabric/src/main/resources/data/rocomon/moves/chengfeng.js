{
  name: "Chengfeng",

  desc: "乘风（洛克王国）：自己获得速度+120。",
  shortDesc: "自己获得速度+120。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 2,
  rocoBattleSide: "both",
  rocoSkill: "skill_000691",

  ignoreImmunity: true,
  flags: {},
  target: "self",
  type: "rocofly",

  rocoFx: {boost: {spe: 12}},
  onHit(target, source, move) {
    const battle = source.battle;
    if (battle.__gbRocoEnabled) {
      const st = battle.dex.conditions.get("rocooptics").state(source, source, move);
      battle.dex.conditions.get("rocooptics").addLayers(st, "speed", 120);
      return;
    }
    const fx = battle.dex.conditions.get("rocofx");
    if (fx.exists && fx.apply) fx.apply(battle, source, target, move, "self");
  },
}
