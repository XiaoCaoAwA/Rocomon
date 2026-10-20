{
  name: "Guowangdeweiyan",
  /* “国王”的威严（洛克王国世界 skill_000211，鸭吉吉国王 yajijishouling 独有）：
     百科原文「鸭吉吉国王的种族资质大幅增加，能耗为1的技能威力+50%。」
     前半句是**种族资质**，不是战斗内效果 ⇒ 它落在物种文件自己身上：
     yajijishouling.json 的 baseStats 现读合计 607（普通鸭吉吉 471），已经是百科那条记录的数，
     所以这条特性只实现后半句。后半句与挺起胸脯（tingqixiongpu）逐字同一条规则。 */
  num: -20261004,
  rating: 4,
  desc: [
    "\"King\"'s Majesty (Roco Kingdom, skill_000211): moves whose energy cost is exactly 1 get",
    "+50% power. The race-quality half of the sentence lives in the species' base stats, not here.",
  ],
  shortDesc: "Moves costing 1 energy gain +50% power.",
  rocoBattleSide: "roco",  /* 判据是「这条招能耗恰好 1」，读的是 rocoenergy 那本账 */
  rocoNativeDesc: true,    /* 关着那一档整条不生效 ⇒ 屏上换一句"只在洛克玩法里生效"（与挺起胸脯同一格坦白） */

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  /* 判定只问那一座桥（0.4.120 唯一出处；桥断=默认开着）。铁律 #33：辅助函数从 this.effect.* 调。 */
  rocoOn(pokemon) {
    const battle = pokemon && pokemon.battle;
    if (!battle) return true;
    const gateNow = battle.dex.conditions.get("rocoenergy");
    return !gateNow || !gateNow.exists || typeof gateNow.rocoOn !== "function" || gateNow.rocoOn() !== false;
  },

  /* 与 tingqixiongpu 同一条缝（BasePower，_probe/gw_ability_seams.js ③ 量的）。
     为什么不复用：每个特性是一个独立的数据文件，引擎不给特性之间 import；
     这四行抄一份，比造一个"共享基类"再让两个文件去够它更不容易漂（两边各自可读）。 */
  onBasePower(basePower, attacker, defender, move) {
    if (!attacker || !move || move.category === "Status") return;
    if (!this.effect.rocoOn(attacker)) return;   /* 关着 ⇒ 洛克的价账不在，这一条整条静默 */
    if ((move.id || "") === "jueneng") return;
    const battle = attacker.battle || this.battle;
    const energy = battle.dex.conditions.get("rocoenergy");
    if (!energy.exists) return;
    if (energy.getMoveEnergyCost(battle, attacker, move) !== 1) return;
    return this.chainModify(1.5, 1);
  },
}
