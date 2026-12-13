{
  name: "Siyao",

  desc: "撕咬（洛克王国）：造成物伤，3连击，若自己的生命低于50%，本次技能连击数+2。",
  shortDesc: "造成物伤，3连击，若自己的生命低于50%，本次技能连击数+2。",

  accuracy: true,
  basePower: 20,
  category: "Physical",
  pp: 15,
  priority: 0,

  multihit: 3,

  rocoEnergy: 3,
  rocoBattleSide: "both",
  rocoSkill: "skill_000770",

  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocodark",

  rocoFx: {combo: 2, hpBelow: 50},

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
