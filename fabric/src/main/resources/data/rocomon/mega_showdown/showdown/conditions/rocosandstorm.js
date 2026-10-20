{
  name: "Roco Sandstorm",
  /* 沙暴（词条 3006）：「天气为沙暴时，双方的地系技能能耗减半。」
     来源招：沙涌（skill_000507，「将天气改为沙暴，持续8回合。」）。

     这条和另外三条天气不一样：它改的不是伤害而是**能耗**，而能耗的唯一算价口在
     rocoenergy.js 的 moveCost → applyCostMods（技能格上那串数字、置灰判定、扣费三处都吃它）。
     所以规则写在本文件里、由 applyCostMods 反过来问一句「当前天气要不要改价」，
     天气文件不去改能量的算价逻辑 —— 两边的方向不能反，否则以后每加一条天气都要动能量。 */
  effectType: "Weather",
  duration: 8,
  rocoWeather: "rocosandstorm",
  /* 天光按这一条决定自己变成什么系别（甲方 2026-09-30：沙暴地系）。 */
  rocoType: "rocoground",
  rocoWikiId: "3006",
  /* 全场角标的原图出处（词条 3006 没有 icon ⇒ 拿开出这块天气那条招「沙涌」的招式图）。
     只有 packbuild/gen_weather_badge.py 读这个键，Java 不认。 */
  fieldArtSrc: "Skill_708021.png",
  rocoCostType: "rocoground",

  /* 向上取整：向下取整会把 1 能耗的地系小招减成免费招（0 点），
     而百科那句只说「减半」，没说哪条招可以不要钱。 */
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
