{
  name: "Roco Weather",

  effectType: "SideCondition",

  banned: ["raindance", "sandstorm", "hail", "primordialsea", "desolateland", "deltastream", "sunnyday"],

  installBothSides(battle, source) {

    for (const side of battle.sides) {
      if (side && !side.sideConditions.rocoweather) side.addSideCondition("rocoweather", source);
    }
  },

  rocoWeather: ["rocorain", "rocosandstorm", "rocosnowstorm", "rocostorm", "rocosunnyday", "rocodream"],

  onSetWeather(target, source, weather) {

    const b = this.battle || this;
    const en = b.dex.conditions.get("rocoenergy");
    if (en && en.exists && typeof en.rocoOn === "function" && en.rocoOn() === false) {

      if (this.effect.rocoWeather.indexOf(weather.id) >= 0) return false;
      return;
    }
    if (this.effect.banned.indexOf(weather.id) >= 0) {

      if (weather.id === "sunnyday") {
        b.field.setWeather("rocosunnyday", source, this.effect);
        return null;
      }
      return false;
    }
  },
}
