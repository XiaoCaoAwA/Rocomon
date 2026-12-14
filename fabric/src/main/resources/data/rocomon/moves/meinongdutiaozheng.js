{
  name: "Meinongdutiaozheng",

  desc: "酶浓度调整（洛克王国）：减伤80%，应对攻击：自己回复20%生命。",
  shortDesc: "减伤80%，应对攻击：自己回复20%生命。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 3,
  rocoBattleSide: "both",
  rocoSkill: "skill_000353",

  ignoreImmunity: true,
  flags: {},
  target: "self",
  type: "rocograss",

  rocoDefend: true,
  rocoCounter: "attack",
  rocoReduce: 80,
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
    this.heal(Math.floor(source.maxhp * 20 / 100), source, source, move);
  },
}
