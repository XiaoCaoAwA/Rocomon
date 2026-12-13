{
  name: "Bianfu",

  desc: "蝙蝠（洛克王国）：造成物伤，并吸血100%。",
  shortDesc: "造成物伤，并吸血100%。",

  accuracy: true,
  basePower: 65,
  category: "Physical",
  pp: 15,
  priority: 0,

  rocoEnergy: 2,
  rocoBattleSide: "both",
  rocoSkill: "skill_000768",

  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocodark",

  rocoFx: {drainOnce: 100},

  onModifyMove(move, attacker) {
    const fx = attacker.battle.dex.conditions.get("rocofx");
    if (fx.exists && fx.preMove) fx.preMove(attacker.battle, attacker, move);
  },
  onHit(target, source, move) {
    const battle = source.battle;
    const fx = battle.dex.conditions.get("rocofx");
    if (fx.exists && fx.apply) fx.apply(battle, source, target, move, "self");
  },
}
