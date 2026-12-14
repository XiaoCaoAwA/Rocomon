{
  name: "Xuetishen",

  desc: "雪替身（洛克王国）：减伤70%，应对攻击：回复能量，回复值等于被应对技能能耗的2倍。",
  shortDesc: "减伤70%，应对攻击：回复能量，回复值等于被应对技能能耗的2倍。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 2,
  rocoBattleSide: "both",
  rocoSkill: "skill_000553",

  ignoreImmunity: true,
  flags: {},
  target: "self",
  type: "rocoice",

  rocoDefend: true,
  rocoCounter: "attack",
  rocoReduce: 70,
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

    const foe = c.declaredMove(battle, source);
    const cost = foe && typeof foe.rocoEnergy === "number" ? foe.rocoEnergy : 0;
    const en = battle.dex.conditions.get("rocoenergy");
    if (cost && en.exists && en.addEnergy) en.addEnergy(battle, source, cost * 2);
  },
}
