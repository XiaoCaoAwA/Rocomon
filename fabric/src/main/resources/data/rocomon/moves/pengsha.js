{
  name: "Pengsha",

  desc: "捧杀（洛克王国）：减伤90%，应对攻击：敌方获得1层萌化。",
  shortDesc: "减伤90%，应对攻击：敌方获得1层萌化。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 4,
  rocoBattleSide: "both",
  rocoSkill: "skill_000732",

  ignoreImmunity: true,
  flags: {},
  target: "normal",
  type: "rococute",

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
    const mh = battle.dex.conditions.get("menghua");

    if (mh.exists && mh.huadiePrevo && mh.huadiePrevo(battle, target) && mh.huadieApply) {
      mh.huadieApply(battle, target);
    }
  },
}
