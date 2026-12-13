{
  name: "Roco Rain",

  effectType: "Weather",
  duration: 8,
  rocoWeather: "rocorain",

  rocoType: "rocowater",
  rocoWikiId: "3008",

  fieldArtSrc: "Skill_705019.png",

  onWeatherModifyDamage(damage, attacker, defender, move) {
    if (defender.effectiveWeather() !== "rocorain") return;
    if (move.type === "rocowater") {
      this.debug("洛克雨天：水系威力+75%");
      return this.chainModify(1.75);
    }
  },

  onFieldStart(field, source, effect) {
    this.add("-weather", "RocoRain");
  },

  onFieldResidualOrder: 1,
  onFieldResidual() {
    this.add("-weather", "RocoRain", "[upkeep]");
  },

  onFieldEnd() {
    this.add("-weather", "none");
  },
}
