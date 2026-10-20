{
  name: "Liuxuesheng",
  /* 留学生（洛克王国世界 skill_000149，学院呱呱 xueyuanguagua 独有）：
     百科原文「自己全技能能耗+2，可以学习全部攻击技能石。」
     甲方 2026-10-11 的口径 = 同一枚特性在两套玩法里各跑一句（「两套按系统换，切换系统后介绍
     也会变，效果也是」）：
       洛克玩法开着   = 百科那句「全技能能耗+2」；
       关着（宝可那一套）= 「出场时，自己的速度降低20%」。
         （旧那一档是「非本系伤害 −10% + 速度 −10%」，被甲方 2026-10-12 那句
          「特性效果改成出场降低20%速度在cobblmon中，洛克照旧」翻案 ⇒ 伤害那一半整条摘掉。）
     屏上那两句介绍跟着换：`rocoNativeDesc: true` 是新开的通道（RocoScripts 认这一行，
     那颗 client 注入把它换成 lang 键 `rocomon.ability.liuxuesheng.native.desc`）。 */
  num: -20261004,
  rating: 4,
  desc: [
    "Exchange Student (Roco Kingdom, skill_000149): with the Roco battle system ON, every move this",
    "Pokemon carries costs 2 more energy. With it OFF the same ability reads",
    "「出场时，自己的速度降低20%」 instead — one ability, two sentences,",
    "both chosen by the single 洛克王国对战系统 switch. The second half of the wiki sentence",
    "(\"can learn every offensive skill stone\") is carried by the species learnset instead",
    "(see the note at the bottom), not by this ability.",
  ],
  shortDesc: "Roco system: all moves cost +2 energy. Cobblemon system: speed is multiplied by 0.8 while it is on the field.",
  rocoBattleSide: "roco",  /* 推的是洛克的能量价账 ⇒ 归属那一栏照旧是 roco（这一栏现在只喂配对表，不再决定"关着换成谁"） */
  rocoNativeDesc: true,    /* 关着时屏上换 `cobblemon.ability.liuxuesheng.native.desc` 那一句 */

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  /* 闸的判定只问那一座桥（0.4.120，唯一出处；桥断=默认开着，与那座桥自己 `!== false` 同一侧）。
     ⚠ **`this` 有两种，写错就是 TypeError 而不是静默**（铁律 #33 的轴反过来那一面）：
       · `on*` 处理器里的 `this` 是 Battle 的事件代理，数据对象在 `this.effect` 上 ⇒ 写 `this.effect.rocoOn(…)`；
       · `rocoModifyMoveCost` 是 rocoenergy **直接拿数据对象调的**
         （`conditions/rocoenergy.js` 那句 `ab.rocoModifyMoveCost(battle, pokemon, move, c)`）⇒
         那里的 `this` 就是这份数据本身，`this.effect` 根本不存在 ⇒ 必须写 `this.rocoOn(…)`。
       这一格第一次就跑在错的那一支上（台子里 `TypeError: Cannot read properties of undefined
       (reading 'rocoOn')`），别再照"处理器里都写 this.effect."顺手改回来。 */
  rocoOn(pokemon) {
    const battle = pokemon && pokemon.battle;
    if (!battle) return true;
    const gateNow = battle.dex.conditions.get("rocoenergy");
    return !gateNow || !gateNow.exists || typeof gateNow.rocoOn !== "function" || gateNow.rocoOn() !== false;
  },

  /* 缝 = rocoenergy.applyCostMods 里那条「能量问特性」（实测判据 _probe/gw_ability_seams.js ⑥：
     不挂 5、挂上 7）。夹在 [1,8] 由 clampCost 兜。号位不参与：这条说的是"全技能"。 */
  rocoModifyMoveCost(battle, pokemon, move, cost) {
    if (!move || (move.id || "") === "jueneng") return cost;
    if (!this.rocoOn(pokemon)) return cost;   /* 关着 ⇒ 洛克的价账不在，一格都不许多收（这里的 this 是数据对象本身） */
    return cost + 2;
  },

  /* ---- 以下那一条只在关着那一侧跑（甲方 2026-10-12 那句
     「特性效果改成出场降低20%速度在cobblmon中，洛克照旧」）----
     它是**静默乘子**：不动段位、不发 -boost/-unboost。±20% 塞不进 Showdown 那张段位表
     （原生一档 = ×1.5），所以只能走 Modify* 事件；「出场」在这里 = **整场**都带着这一笔。
     ⚠ 为什么不是"按招式算"：_probe/tmp_spe_move_seam.js 量到引擎算出手顺序那一刻
       （sim/battle.js 的 getActionSpeed → getStat("spe")，形参里没有招式）把速度问了 14 次、
       读到招式名 **0 次** ⇒ 那一刻招式还没定，判不了"这一招是不是非本系"。
     ⚠ 旧那一支 `onBasePower`（非本系伤害 ×0.9）**已被甲方这句翻案、整条摘掉** ⇒
       台子里 ABE 那两条伤害断言也跟着从"×0.9 的凭据"翻成"一格都不许多罚的凭据"（一条没删）。 */
  onModifySpe(spe, pokemon) {
    if (!pokemon || this.effect.rocoOn(pokemon)) return;
    return this.chainModify(0.8, 1);
  },

  /* ⚠ 「可以学习全部攻击技能石」这一半**不在特性里做**：本包没有"技能石"这本账 —— 招式全写在
     物种文件的 moves 学习表里，引擎侧没有任何"这只宠能学哪些技能石"的限制系统 ⇒ "解除限制"
     这件事无处可解，能做的是**把那些招直接写进它的学习表并全挂 1 级**。
     甲方 2026-10-12 那句「所有技能学院呱呱无需等级或者技能碟等限制1级就会全部」走的就是这条路
     （落点 = `packbuild/gen_roco_native_learnsets.py` 的 `ALL_NATIVE_AT_1`，只喂两条名册链、
     不进战斗侧那张换盘表；哪些能进共同池、哪些只归 cobblemon 那一栏，按归属通道那条同一口径分）。 */
}
