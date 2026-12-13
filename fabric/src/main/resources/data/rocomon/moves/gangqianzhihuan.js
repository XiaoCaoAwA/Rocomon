{
  name: "Gangqianzhihuan",

  desc: "杠杆置换（洛克王国）：自己回复2能量，交换两侧技能位置。",
  shortDesc: "自己回复2能量，交换两侧技能位置。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 0,
  rocoBattleSide: "both",
  rocoSkill: "skill_000472",

  ignoreImmunity: true,
  flags: {},
  target: "self",
  type: "rocomachine",

  rocoFx: {energy: 2, swap: "pair"},
  onHit(target, source, move) {
    const battle = source.battle;
    const fx = battle.dex.conditions.get("rocofx");
    if (fx.exists && fx.apply) fx.apply(battle, source, target, move, "self");
  },
}
