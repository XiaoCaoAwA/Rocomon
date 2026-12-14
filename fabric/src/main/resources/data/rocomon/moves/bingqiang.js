{
  name: "Bingqiang",

  desc: "冰墙（洛克王国）：减伤80%，应对攻击：敌方获得2层冻结。",
  shortDesc: "减伤80%，应对攻击：敌方获得2层冻结。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 2,
  rocoBattleSide: "both",
  rocoSkill: "skill_000540",

  ignoreImmunity: true,
  flags: {},
  target: "normal",
  type: "rocoice",

  rocoDefend: true,
  rocoCounter: "attack",
  rocoReduce: 80,
  rocoMark: "freezemark",
  rocoMarkStacks: 2,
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
    if (st) st.left = 0.20;
    const c = battle.dex.conditions.get("rococounter");
    if (!c.exists || !c.resolveResponse(battle, source, move)) return;
    target.side.addSideCondition("freezemark", source, move);
  },
}
