{
  name: "RocoSunnyDay",

  effectType: "Weather",
  duration: 8,
  rocoWeather: "rocosunnyday",

  rocoType: "rocofire",

  onWeatherModifyDamage(damage, attacker, defender, move) {
    if (defender.effectiveWeather() !== "rocosunnyday") return;

    if (move.type === "rocofire") {
      this.debug("适配晴天：火系威力+75%");
      return this.chainModify(1.75);
    }
  },

  onFieldStart(field, source, effect) {
    this.add("-weather", "RocoSunnyDay");
  },

  onFieldResidualOrder: 1,
  onFieldResidual() {

    this.add("-weather", "RocoSunnyDay", "[upkeep]");
  },

  onFieldEnd() {
    this.add("-weather", "none");
  },
}
