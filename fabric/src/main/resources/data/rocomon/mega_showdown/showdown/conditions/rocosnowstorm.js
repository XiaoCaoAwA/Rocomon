{
  name: "Roco Snowstorm",

  effectType: "Weather",
  duration: 8,
  rocoWeather: "rocosnowstorm",

  rocoType: "rocoice",
  rocoWikiId: "3007",

  fieldArtSrc: "Skill_709009.png",
  rocoMark: "freezemark",
  rocoStacksPerTurn: 2,

  onFieldStart(field, source, effect) {
    this.add("-weather", "RocoSnowstorm");
  },

  onFieldResidualOrder: 2,
  onFieldResidual() {
    this.add("-weather", "RocoSnowstorm", "[upkeep]");

    for (const side of this.sides) {
      if (!side || !side.active.some((p) => p && p.hp)) continue;
      for (let i = 0; i < this.effect.rocoStacksPerTurn; i++) {
        side.addSideCondition(this.effect.rocoMark, side.active[0], this.effect);
      }
    }
  },

  onFieldEnd() {
    this.add("-weather", "none");
  },
}
