{
  name: "Roco Rain",
  /* 雨天（词条 3008）：「天气为雨天时，双方的水系技能威力+75%。」
     来源招：落雨（skill_000427，「将天气改为雨天，持续8回合。」）。
     钉的接缝是 battle-actions.js:2213 的 runEvent("WeatherModifyDamage", attacker, defender, move, damage)，
     MSD 内置的雨天就是在这里给 Water ×1.5 —— 洛克这条按百科给 ×1.75，且只认洛克的 rocowater。 */
  effectType: "Weather",
  duration: 8,
  rocoWeather: "rocorain",
  /* 这条天气的「天气系别」：天光（skill_000460「本技能系别和天气系别相同」）现读这里，
     不在招式上抄第二张表。对应关系是甲方 2026-09-30 给的口径。 */
  rocoType: "rocowater",
  rocoWikiId: "3008",
  /* HUD 上那一格全场角标的原图出处（词条 3008 在百科的图标表里**没有 icon**，
     和奉献那一枚同一处境）⇒ 就近拿"能开出这块天气的那条招"的招式图当原图。
     这个键只有 `packbuild/gen_weather_badge.py` 读（Java 不认它），改了要重跑那个脚本 + 预览门。 */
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
