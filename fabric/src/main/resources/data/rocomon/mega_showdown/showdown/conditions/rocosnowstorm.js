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
      /* One weather application adds two layers. Only an active opposing
         Hide and Seek holder can claim it, even if someone else set the weather.
         Freeze itself rejects immune targets and a full stack. */
      const owner = side.foe?.active.find(p => p?.hp && p.ability === "zhuomicang" && !p.ignoringAbility());
      const weather = {...this.effect, rocoMarkStacks:this.effect.rocoStacksPerTurn};
      side.addSideCondition(this.effect.rocoMark, owner || side.active.find(p => p?.hp), weather);
    }
  },

  onFieldEnd() {
    this.add("-weather", "none");
  },
}
