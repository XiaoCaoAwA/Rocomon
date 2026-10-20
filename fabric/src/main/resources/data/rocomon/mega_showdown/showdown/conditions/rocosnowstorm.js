{
  name: "Roco Snowstorm",
  /* 暴风雪（词条 3007）：「天气为暴风雪时，双方每回合结束获得2层冻结。（冰系精灵免疫此效果）」
     来源招：冬至（skill_000555，「将天气改为暴风雪，持续8回合。」）。
     冻结就是 0.4.57 那枚 freezemark（词条 1004：冻 5% 生命，血不够就力竭），
     所以这里只负责「每回合递两层」，免疫判定交给印记自己的 isMarkImmune ——
     不在这儿再抄一遍冰系名单，两处口径迟早会漂。 */
  effectType: "Weather",
  duration: 8,
  rocoWeather: "rocosnowstorm",
  /* 天光按这一条决定自己变成什么系别（甲方 2026-09-30：暴风雪冰系）。 */
  rocoType: "rocoice",
  rocoWikiId: "3007",
  /* 全场角标的原图出处（词条 3007 没有 icon ⇒ 拿「冬至」的招式图）。只有 gen_weather_badge.py 读。 */
  fieldArtSrc: "Skill_709009.png",
  rocoMark: "freezemark",
  rocoStacksPerTurn: 2,

  onFieldStart(field, source, effect) {
    this.add("-weather", "RocoSnowstorm");
  },

  onFieldResidualOrder: 2,
  onFieldResidual() {
    this.add("-weather", "RocoSnowstorm", "[upkeep]");
    /* 「双方」是字面意思：自己那侧也照吃。免疫的那一方 addSideCondition 自己返回 false。
       handler 里的 this 就是 Battle 本人（引擎用 effect proxy 包了一层），
       所以取 sides 是 this.sides —— 写成 this.battle 是真机上一条红字。 */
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
