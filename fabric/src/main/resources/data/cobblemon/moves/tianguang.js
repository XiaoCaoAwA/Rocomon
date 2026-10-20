{
  name: "Tianguang",
  /* 洛克百科 skill_000460「天光」（攻击 / 光系）：造成魔伤，本技能系别和天气系别相同。 */
  desc: "天光（洛克王国）：造成魔伤，本技能系别和天气系别相同。",
  shortDesc: "造成魔伤，本技能系别和天气系别相同。",

  /* 洛克没有命中检定 —— 命中/闪避已经从战斗里移除，A 族一律必中。 */
  accuracy: true,
  basePower: 95,
  category: "Special",
  pp: 15,
  priority: 0,
  /* 能耗照抄百科 energy 字段，别掉进通用公式（那条只看威力/命中）。 */
  rocoEnergy: 3,
  rocoBattleSide: "both",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
  rocoSkill: "skill_000460",
  /* 洛克没有免疫 —— 官方克制表里不存在 0 倍格。这句同时也是保命：引擎的
     hitStepTypeImmunity 会拿招式系别去跑 runImmunity，而 runImmunity 只认它自己那张
     dex.data.TypeChart 里的系别名（sim/dex-data.js 的 isName 还要求首字母大写），
     roco* 不在里面时不是「按等倍算」而是直接 throw，战斗里就变成玩家看到的红字。
     真正按 3x/2x/1x 打的那步在 getEffectiveness，走 MSD 合并进来的 typecharts。 */
  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocolight",
  /* 百科原文「造成魔伤，本技能系别和天气系别相同。」。系别跟着当前天气换，走的是引擎自己那条 ModifyType：
     sim/battle-actions.js:553 的 singleEvent 和 573 的 runEvent 都在同一个 move 克隆上就地改 type，
     原生招式表里 Weather Ball（天气球）就是同一副写法 —— 不新造事件、不加 mixin。
     两张表、一个闸（甲方 2026-10-05）：闸=关（原生那一侧）时**原生天气**按他点的那张表换成
     原生系别（晴=火 / 雨=水 / 沙暴=岩 / 降雪=冰）；闸=开、或场上是洛克自己的四条天气时，
     照旧走各天气条件自己声明的 rocoType（晴天那条是我们适配过的同名覆盖 ⇒ rocofire）。
     闸的判定问 rocoenergy.rocoOn() 那唯一一处，不在这条招上写第二份。 */
  onModifyType(move, pokemon) {
    const weather = pokemon.effectiveWeather();
    if (!weather) return;
    const NATIVE_WEATHER_TYPE = { sunnyday: "Fire", raindance: "Water", sandstorm: "Rock", hail: "Ice", snowscape: "Ice" };
    const en = pokemon.battle.dex.conditions.get("rocoenergy");
    const off = en && en.exists && typeof en.rocoOn === "function" && en.rocoOn() === false;
    if (off && NATIVE_WEATHER_TYPE[weather]) {
      move.type = NATIVE_WEATHER_TYPE[weather];
      return;
    }
    const w = pokemon.battle.dex.conditions.get(weather);
    if (w && w.exists && w.rocoType) move.type = w.rocoType;
  },
}
