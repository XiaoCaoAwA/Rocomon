{
  name: "Pokong",
  /* 破空（洛克王国世界 skill_000230，霜翼领主 lanniaoshouling 独有）：
     百科原文「若先于敌方攻击，本次技能威力+75%。」—— 与顺风同一条判据，只有倍率不同。 */
  num: -20261004,
  rating: 4,
  desc: [
    "Skybreaker (Roco Kingdom, skill_000230): the lord's version of Tailwind — when this Pokemon",
    "acts before the target, this hit gets +75% power.",
  ],
  shortDesc: "+75% power when attacking before the target.",
  rocoBattleSide: "both",  /* 只看先手与威力，两边都成立 */

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  /* 同速不算先手、先制招必定先手：两条口径与 shunfeng.js 逐字一致（那边的注释是出处）。
     两家分开的代价就是"改一处要记得改两处"，所以沙盒 AB 组把这两条规则的**判据形状**钉成了断言，
     漏改另一边会红。 */
  onBasePower(basePower, attacker, defender, move) {
    if (!attacker || !defender || !move || move.category === "Status") return;
    const first = (move.priority || 0) > 0 || attacker.getActionSpeed() > defender.getActionSpeed();
    if (!first) return;
    return this.chainModify(1.75, 1);
  },
}
