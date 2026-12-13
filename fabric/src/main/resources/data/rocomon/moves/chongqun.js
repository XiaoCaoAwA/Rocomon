{
  name: "Chongqun",

  desc: "虫群（洛克王国）：造成物伤，1连击，本技能会受奉献影响。",
  shortDesc: "造成物伤，1连击，本技能会受奉献影响。",

  accuracy: true,
  basePower: 20,
  category: "Physical",
  pp: 15,
  priority: 0,

  multihit: 1,

  rocoEnergy: 7,
  rocoBattleSide: "both",
  rocoSkill: "skill_000635",

  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocobug",

  rocoFengxianUser: true,
  basePowerCallback(pokemon, target, move) {
    const fx = pokemon.side.battle.dex.conditions.get("fengxianmark");
    return 20 + (fx.exists ? fx.fxBonus(pokemon.side.battle, pokemon, "power") : 0);
  },
  onModifyMove(move, attacker) {
    const battle = attacker.battle;
    const fx = battle.dex.conditions.get("fengxianmark");
    if (!fx.exists) return;

    const drain = fx.fxBonus(battle, attacker, "lifesteal");
    if (drain) {
      const g = battle.dex.conditions.get("rocogain");
      if (g.exists && g.addDrainOnce) g.addDrainOnce(battle, attacker, drain);
    }

  },

}
