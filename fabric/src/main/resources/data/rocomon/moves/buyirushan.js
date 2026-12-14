{
  name: "Buyirushan",

  desc: "不动如山（洛克王国）：减伤90%，应对攻击：自己获得物攻+50%。",
  shortDesc: "减伤90%，应对攻击：自己获得物攻+50%。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 2,
  rocoBattleSide: "both",
  rocoSkill: "skill_000525",

  ignoreImmunity: true,
  flags: {},
  target: "self",
  type: "rocoground",

  rocoDefend: true,
  rocoCounter: "attack",
  rocoReduce: 90,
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
    if (st) st.left = 0.10;
    const c = battle.dex.conditions.get("rococounter");
    if (!c.exists || !c.resolveResponse(battle, source, move)) return;
    this.boost({atk: 5}, source, source, move);
  },
}
