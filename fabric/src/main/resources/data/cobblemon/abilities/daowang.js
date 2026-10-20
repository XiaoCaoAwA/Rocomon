{
  name: "Daowang",
  /* 悼亡（洛克王国世界 skill_000231，恶魔狼王 emolangshouling 独有）：
     百科原文「双方队伍中每有1只力竭的精灵，自己获得双攻+30%。」—— 与悲悯只差"双方"那一格。 */
  num: -20261004,
  rating: 4,
  desc: [
    "Mourning (Roco Kingdom, skill_000231): for each fainted Pokemon on EITHER side's party,",
    "this Pokemon's Attack and Special Attack are raised by 30% (additive per fainted).",
  ],
  shortDesc: "+30% Atk/SpA per fainted Pokemon on both sides.",
  rocoBattleSide: "both",  /* 敌方倒下 ⇒ 同上，只碰段位 */

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  /* 数两侧：battle.sides 全扫。⚠ 对面队伍里"没上场过"的个体也在 side.pokemon 里，
     引擎对它们一样给 fainted 标志（我方 5 只换无可换那条判定用的就是同一本账），
     所以这一条与悲悯共用同一套读法，不另起口径。 */
  faintedBothCount(pokemon) {
    const battle = pokemon.battle;
    if (!battle || !battle.sides) return 0;
    let n = 0;
    for (const side of battle.sides) {
      for (const p of (side.pokemon || [])) if (p && p.fainted) n++;
    }
    return n;
  },

  /* 缝与倍率口径同 beimin.js（面板缝进伤害 = _probe/gw_damage_seam_probe3.js 量死的），
     两家分开写的代价是"改一处记得改两处"，沙盒 AB 组把两侧一起数与只数己方这两条形钉成断言。 */
  onModifyAtk(atk, pokemon) {
    const n = this.effect.faintedBothCount(pokemon);
    if (n <= 0) return;
    return this.chainModify(10 + 3 * n, 10);
  },
  onModifySpA(spa, pokemon) {
    const n = this.effect.faintedBothCount(pokemon);
    if (n <= 0) return;
    return this.chainModify(10 + 3 * n, 10);
  },
}
