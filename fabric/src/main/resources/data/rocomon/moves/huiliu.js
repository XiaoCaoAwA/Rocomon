{
  name: "Huiliu",

  desc: "汇流（洛克王国）：雨天的回合数延长4回合，应对防御：改为延长8回合。",
  shortDesc: "雨天的回合数延长4回合，应对防御：改为延长8回合。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 1,
  rocoBattleSide: "both",
  rocoSkill: "skill_000447",

  ignoreImmunity: true,
  flags: {},
  target: "all",
  type: "rocowater",

  rocoCounter: "defend",
  rocoExtendWeather: "rocorain",
  rocoExtend: 4,
  rocoExtendCounter: 8,

  onModifyPriority(priority, pokemon) {
    const c = pokemon.battle.dex.conditions.get("rococounter");
    if (c.exists && c.succeeded(pokemon.battle, pokemon, this.effect)) {
      return priority + c.FIRST_MOVE_BONUS;
    }
    return priority;
  },
  onHitField(target, source, move) {
    const battle = source.battle;
    const field = battle.field;
    if (field.weather !== "rocorain") return;
    if (!field.weatherState.duration) return;
    let extra = 4;
    const c = battle.dex.conditions.get("rococounter");
    if (c.exists && c.resolveResponse(battle, source, move)) extra = 8;
    field.weatherState.duration += extra;
    if (battle.__gbRocoEnabled) battle.add("-rocolog", "field", "rocorain", "raise",
      field.weatherState.duration - extra, field.weatherState.duration);
    this.debug("汇流：雨天延长 " + extra + " 回合，延长后还剩 " + field.weatherState.duration + " 回合");
    return true;
  },
}
