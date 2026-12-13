{
  name: "Tianguang",

  desc: "天光（洛克王国）：造成魔伤，本技能系别和天气系别相同。",
  shortDesc: "造成魔伤，本技能系别和天气系别相同。",

  accuracy: true,
  basePower: 95,
  category: "Special",
  pp: 15,
  priority: 0,

  rocoEnergy: 3,
  rocoBattleSide: "both",
  rocoSkill: "skill_000460",

  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocolight",

  onModifyType(move, pokemon) {
    const weather = pokemon.effectiveWeather();
    if (!weather) return;
    const NATIVE_WEATHER_TYPE = { sunnyday: "Fire", raindance: "Water", sandstorm: "Rock", hail: "Ice", snowscape: "Ice" };
    const en = pokemon.battle.dex.conditions.get("rocoenergy");
    const off = en && en.exists && typeof en.rocoOn === "function" && en.rocoOn() === false;
    if (off && NATIVE_WEATHER_TYPE[weather]) {
      move.type = NATIVE_WEATHER_TYPE[weather];
      return;
    }
    const w = pokemon.battle.dex.conditions.get(weather);
    if (w && w.exists && w.rocoType) move.type = w.rocoType;
  },
}
