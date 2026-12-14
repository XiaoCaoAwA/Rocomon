{
  name: "Huoyanhudun",

  desc: "火焰护盾（洛克王国）：减伤70%，应对攻击：敌方获得6层灼烧。",
  shortDesc: "减伤70%，应对攻击：敌方获得6层灼烧。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 2,
  rocoBattleSide: "both",
  rocoSkill: "skill_000391",

  ignoreImmunity: true,
  flags: {},
  target: "normal",
  type: "rocofire",

  rocoDefend: true,
  rocoCounter: "attack",
  rocoReduce: 70,
  rocoMark: "burnmark",
  rocoMarkStacks: 6,
  onModifyPriority(priority, pokemon) {
    const c = pokemon.battle.dex.conditions.get("rococounter");
    if (c.exists && c.succeeded(pokemon.battle, pokemon, this.effect)) {
      return priority + c.FIRST_MOVE_BONUS;
    }
    return priority;
  },

  onHit(target, source, move) {
    const battle = source.battle;
    source.addVolatile("rocoshield", source, move);
    const st = source.volatiles.rocoshield;
    if (st) st.left = 0.30;
    const c = battle.dex.conditions.get("rococounter");
    if (!c.exists || !c.resolveResponse(battle, source, move)) return;
    target.side.addSideCondition("burnmark", source, move);
  },
}
