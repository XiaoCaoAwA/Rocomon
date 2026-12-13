{
  name: "Roco Sandstorm",

  effectType: "Weather",
  duration: 8,
  rocoWeather: "rocosandstorm",

  rocoType: "rocoground",
  rocoWikiId: "3006",

  fieldArtSrc: "Skill_708021.png",
  rocoCostType: "rocoground",

  modifyMoveCost(battle, pokemon, move, cost) {
    if (!move || move.type !== this.rocoCostType) return cost;
    return Math.max(1, Math.ceil(cost / 2));
  },

  onFieldStart(field, source, effect) {
    this.add("-weather", "RocoSandstorm");
  },

  onFieldResidualOrder: 2,
  onFieldResidual() {
    this.add("-weather", "RocoSandstorm", "[upkeep]");
  },

  onFieldEnd() {
    this.add("-weather", "none");
  },
}
