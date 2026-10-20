{
  name: "Tingqixiongpu",
  /* 挺起胸脯（洛克王国世界 skill_000013，鸭吉吉一家六只的族特性）：
     「携带的能耗为1的技能，威力+50%。」—— 百科原文逐字（= 开着洛克玩法那一档）。
     关着那一档换成甲方 2026-10-11 那句「基础威力不高于 60 的攻击技能，伤害 ×1.5」（见文末那颗缝）。
     ⚠ name 必须 ASCII 且 toID(name) == 文件名（和铁律 #6 对条件那条同一条口径）：
        Cobblemon 拿它掏 `cobblemon.ability.<id>` 这类键，中文名会被掏成空串。 */
  num: -20261004,
  rating: 4,
  desc: [
    "Ting Qi Xiong Pu (Roco Kingdom, skill_000013): moves whose energy cost is exactly 1 get",
    "+50% power. The cost is read from rocoenergy.moveCost, i.e. the same number the move",
    "tiles show in battle, so the buff and the UI can never disagree.",
  ],
  shortDesc: "Moves costing 1 energy gain +50% power.",
  rocoBattleSide: "roco",  /* 开着那一档读「这条招能耗恰好 1」= rocoenergy 那本账；关着那一档换成「基础威力 ≤60」（甲方 2026-10-11），两本都不是原生那套 ⇒ 仍然归 roco */
  rocoNativeDesc: true,    /* 两套玩法各一句介绍：关着那句 = 「基础威力不高于 60 的攻击技能，伤害 ×1.5。」（lang 的 .native.desc） */

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  /* 判定只问那一座桥（0.4.120 唯一出处；桥断=默认开着）。铁律 #33：辅助函数从 this.effect.* 调。 */
  rocoOn(pokemon) {
    const battle = pokemon && pokemon.battle;
    if (!battle) return true;
    const gateNow = battle.dex.conditions.get("rocoenergy");
    return !gateNow || !gateNow.exists || typeof gateNow.rocoOn !== "function" || gateNow.rocoOn() !== false;
  },

  /* 缝 = BasePower（sim/battle-actions.js:2093 runEvent("BasePower", source, target, move, basePower)）
     量过：参数顺序 (basePower, attacker, defender, move)，在**攻方**的 handler 上命中，
     chainModify 真的乘进最终伤害（_probe/gw_ability_seams.js ③，基线 85 那发读得到 -damage；
     Node 台 ABE 组 2026-10-11 那一批也是拿 40 / 60 / 85 三条真出手量的）。
     开着那一档的能耗用 getMoveEnergyCost 现算 —— 它内部已经走过 applyCostMods（湿润印记 -1、天气改价、
     特性加价都在里面），所以"屏上那格写着 1"和"这条特性生效"是同一个数，不会一边说 1 一边说 2。 */
  onBasePower(basePower, attacker, defender, move) {
    if (!attacker || !move || move.category === "Status") return;
    /* 关着「洛克王国对战系统」⇒ 甲方 2026-10-11 那句「基础威力不高于 60 的攻击技能，伤害 ×1.5」。
       ⚠ 判的是**事件里这个 basePower**（号位加成 / basePowerCallback 都算完之后的实际基础威力），
         不是 move.basePower —— 后者会把「聚能之后」「按体重定威力」那一族读到旧值。
       ⚠ 「不高于 60」**含** 60（Node 台拿一条正好 60 威力的魔法叶钉着这一格）。
       ⚠ 65 那条拍击关着不涨、开着才涨 ⇒ 关着看威力、开着看价账，两本账不许互相冒名。
       这一档是 2026-10-11 之前那句「关着整条静默」的替换（他自己改口，只改了这一枚；
       “国王”的威严照旧静默 ⇒ 那边没有下面这一支）。 */
    if (!this.effect.rocoOn(attacker)) {
      if (basePower > 0 && basePower <= 60) return this.chainModify(1.5, 1);
      return;
    }
    if ((move.id || "") === "jueneng") return;
    const battle = attacker.battle || this.battle;
    const energy = battle.dex.conditions.get("rocoenergy");
    if (!energy.exists) return;
    if (energy.getMoveEnergyCost(battle, attacker, move) !== 1) return;
    return this.chainModify(1.5, 1);
  },
}
