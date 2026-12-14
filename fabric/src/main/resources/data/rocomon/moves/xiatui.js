{
  name: "Xiatui",

  desc: "吓退（洛克王国）：减伤60%，应对攻击：敌方脱离。",
  shortDesc: "减伤60%，应对攻击：敌方脱离。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 2,
  rocoBattleSide: "both",
  rocoSkill: "skill_000328",

  ignoreImmunity: true,
  flags: {},
  target: "normal",
  type: "roconormal",

  rocoDefend: true,
  rocoCounter: "attack",
  rocoReduce: 60,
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
    if (st) st.left = 0.40;
    const c = battle.dex.conditions.get("rococounter");
    if (!c.exists || !c.resolveResponse(battle, source, move)) return;
    if (target && target.hp && battle.canSwitch(target.side)) {
      if (battle.__gbRocoEnabled) target.m.rocoFeatherExit = battle.turn;
      else target.forceSwitchFlag = true;
    }
  },
}
