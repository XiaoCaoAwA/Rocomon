{
  name: "Roco Storm",

  effectType: "Weather",
  duration: 8,
  rocoWeather: "rocostorm",

  rocoType: "rocoelectric",
  rocoWikiId: "3021",

  fieldArtSrc: "Skill_110034.png",
  rocoMark: "indictmark",
  rocoStacksPerTurn: 1,

  onFieldStart(field, source, effect) {
    this.add("-weather", "RocoStorm");
  },

  onFieldResidualOrder: 2,
  onFieldResidual() {
    this.add("-weather", "RocoStorm", "[upkeep]");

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
