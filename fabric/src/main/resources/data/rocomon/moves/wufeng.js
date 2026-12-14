{
  name: "Wufeng",

  desc: "无风（洛克王国）：减伤50%，应对攻击：敌方和自己均脱离。",
  shortDesc: "减伤50%，应对攻击：敌方和自己均脱离。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 2,
  rocoBattleSide: "both",
  rocoSkill: "skill_000715",

  ignoreImmunity: true,
  flags: {},
  target: "normal",
  type: "rocofly",

  rocoDefend: true,
  rocoCounter: "attack",
  rocoReduce: 50,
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
    if (st) st.left = 0.50;
    const c = battle.dex.conditions.get("rococounter");
    if (!c.exists || !c.resolveResponse(battle, source, move)) return;
    if (battle.canSwitch(source.side) && source.hp) source.switchFlag = move.id;
    if (target && target.hp && battle.canSwitch(target.side)) target.forceSwitchFlag = true;
  },
}
