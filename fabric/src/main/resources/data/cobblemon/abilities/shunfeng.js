{
  name: "Shunfeng",
  /* 顺风（洛克王国世界 skill_000045，雪绒鸟/冬羽雀/岚鸟那一家 12 只的族特性）：
     百科原文「若先于敌方攻击，本次技能威力+50%。」 */
  num: -20261004,
  rating: 4,
  desc: [
    "Tailwind (Roco Kingdom, skill_000045): when this Pokemon acts before the target, this hit",
    "gets +50% power. \"Acts before\" is decided from the two action speeds (the same linear",
    "boost scale the rest of the port uses), plus priority moves always count as first.",
  ],
  shortDesc: "+50% power when attacking before the target.",
  rocoBattleSide: "both",  /* 「先于敌方攻击」用 actionSpeed 与先手判，两边都成立 */

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  /* 先手判据是**量的**，不是照名字推的：
     · pokemon.getActionSpeed() 在特性处理器里读得到（_probe/gw_ability_seams.js ⑤：我方 96 / 对面 73）
     · 同速时这两个数读不出先后（引擎靠随机与声明序）⇒ 这里按**严格大于**算先手，
       也就是"同速不算顺风"。这是假设值，百科那句没写同速怎么算，等甲方原文。
     · 先制招（move.priority > 0）不看速度直接算先手 —— 引擎那条队列就是按 (priority, speed) 排的
       （sim/battle.js:2206 action.speed = pokemon.getActionSpeed()，queue 用 priority 压在上面）。 */
  onBasePower(basePower, attacker, defender, move) {
    if (!attacker || !defender || !move || move.category === "Status") return;
    const first = (move.priority || 0) > 0 || attacker.getActionSpeed() > defender.getActionSpeed();
    if (!first) return;
    return this.chainModify(1.5, 1);
  },
}
