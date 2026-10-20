{
  name: "Roco Storm",
  /* 雷鸣（词条 3021）：「天气为雷鸣时，双方每回合结束获得1层引电。（电系精灵免疫此效果）」
     来源招：惊雷（skill_000605，「将天气改为雷鸣，持续8回合。」）。
     引电是词条 3022 那枚独立印记（攒满 2 层放一口 25% 的电伤再清空），见 indictmark.js。
     免疫判定交给印记自己，这里只管每回合递一层。 */
  effectType: "Weather",
  duration: 8,
  rocoWeather: "rocostorm",
  /* 天光按这一条决定自己变成什么系别（甲方 2026-09-30：雷鸣电系）。 */
  rocoType: "rocoelectric",
  rocoWikiId: "3021",
  /* 全场角标的原图出处（词条 3021 没有 icon ⇒ 拿「惊雷」的招式图）。只有 gen_weather_badge.py 读。 */
  fieldArtSrc: "Skill_110034.png",
  rocoMark: "indictmark",
  rocoStacksPerTurn: 1,

  onFieldStart(field, source, effect) {
    this.add("-weather", "RocoStorm");
  },

  onFieldResidualOrder: 2,
  onFieldResidual() {
    this.add("-weather", "RocoStorm", "[upkeep]");
    /* handler 里的 this 就是 Battle 本人（见 rocosnowstorm.js 那条注释），取 sides 用 this.sides。 */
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
