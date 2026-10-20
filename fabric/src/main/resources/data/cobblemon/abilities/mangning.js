{
  name: "Mangning",
  /* 盲拧（洛克王国世界 skill_000085，机械方方 / 多彩方方 / 立方人那一家）：
     百科原文「回合开始时，技能顺序打乱，4号位的技能能耗-4。」 */
  num: -20261004,
  rating: 4,
  desc: [
    "Blind Twist (Roco Kingdom, skill_000085): at the start of each turn this Pokemon's move",
    "order is shuffled (聚能 / Jueneng never moves), and whichever skill sits in slot 4 costs",
    "4 less energy (clamped back into the 1..8 band by rocoenergy, so nothing goes free).",
  ],
  shortDesc: "Roco system: shuffles this Pokemon's move order each turn, slot 4 costs 4 less energy. Cobblemon system: +10% speed.",
  rocoBattleSide: "roco",  /* 洗盘 + 4 号位能耗 -4，两半都长在能量与洛克的出招盘上 */
  rocoNativeDesc: true,    /* 甲方 2026-10-11 ③「切换系统后介绍也会变」⇒ 关着时屏上换 native 那一句 */

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  /* 同一枚特性两套读法（甲方 2026-10-11 ②给的原话）：
       开着 = 百科那句「回合开始时，技能顺序打乱，4号位的技能能耗-4」；
       关着 = 「回合开始加10%速度」，**不洗宝可那一盘、不打折那条价**
              （洗盘改的是玩家自己的技能格顺序、-4 读的是洛克的能量账 ⇒ 原生那一侧两本账都不在）。
     判定只问那一座桥（0.4.120 唯一出处；桥断=默认开着）。
     ⚠ **`this` 有两种，写错就是 TypeError 而不是静默**（铁律 #33 反过来那一面）：
       `on*` 处理器里的 `this` 是事件代理 ⇒ 写 `this.effect.rocoOn(…)`；
       而 `rocoModifyMoveCost` 是 rocoenergy **直接拿数据对象调的**（`ab.rocoModifyMoveCost(...)`）
       ⇒ 那里的 `this` 就是这份数据，`this.effect` 不存在，必须写 `this.rocoOn(…)`。 */
  rocoOn(pokemon) {
    const battle = pokemon && pokemon.battle;
    if (!battle) return true;
    const gateNow = battle.dex.conditions.get("rocoenergy");
    return !gateNow || !gateNow.exists || typeof gateNow.rocoOn !== "function" || gateNow.rocoOn() !== false;
  },

  onModifySpe(spe, pokemon) {
    if (!pokemon || this.effect.rocoOn(pokemon)) return;
    /* 静默乘子：不动段位、不发 -boost（原生那一档没有洛克的段位行，±10% 也塞不进 Showdown 的
       一档 = ×1.5 那张表）。速度那一半只能整场生效 —— 引擎算出手顺序那一刻拿不到招式，
       取证 = _probe/tmp_spe_move_seam.js（被问 14 次、读到招式名 0 次）。 */
    return this.chainModify(1.1, 1);
  },

  /* 时刻 = onBeforeTurn。ability 能不能挂它是**量的**（_probe/gw_ability_seams.js ②）：
     eachEvent("BeforeTurn")（sim/battle.js:2399 → 305）对**所有活跃效果**发事件，特性在其中，
     一个回合恰好一次 ⇒ 不必为它另立一枚系统底座。 */
  onBeforeTurn(pokemon) {
    if (!this.effect.rocoOn(pokemon)) return;
    this.effect.shuffleSlots(pokemon);
  },

  shuffleSlots(pokemon) {
    const battle = pokemon.battle;
    if (!battle || !pokemon.moveSlots) return;
    const idx = [];
    for (let i = 0; i < pokemon.moveSlots.length; i++) {
      const s = pokemon.moveSlots[i];
      if (s && s.id !== "jueneng") idx.push(i);
    }
    if (idx.length < 2) return;
    /* Fisher-Yates，随机数走 battle.random（这场战斗的种子）而不是 Math.random
       —— 同一种子要能复现同一次洗牌，回放与联机两侧才不会各洗各的。 */
    for (let k = idx.length - 1; k > 0; k--) {
      const j = Math.floor(battle.random(idx.length));
      const a = idx[k], c = idx[j];
      const t = pokemon.moveSlots[a];
      pokemon.moveSlots[a] = pokemon.moveSlots[c];
      pokemon.moveSlots[c] = t;
      /* ⚠ 两本账一起挪：pokemon.js:1114 的 clearVolatile 换场时无条件拿 baseMoveSlots 复位技能格，
         只挪 moveSlots = 换一场人打回原形（传动那条 #166 已经踩过一次，同一把尺子）。 */
      if (pokemon.baseMoveSlots && pokemon.baseMoveSlots.length > c) {
        const u = pokemon.baseMoveSlots[a];
        pokemon.baseMoveSlots[a] = pokemon.baseMoveSlots[c];
        pokemon.baseMoveSlots[c] = u;
      }
    }
  },

  /* 「4 号位的技能能耗-4」走 rocoenergy 新加的那条"能量问特性"的缝（同天气那条一个方向）：
     号位读**当前** moveSlots 的下标（3 = 4 号位），所以上面洗过之后这一格跟着变，
     不是"第 4 学的那条招永久 -4"。判据 = _probe/gw_ability_seams.js ⑥（同一条缝，实测 5 → 7）。
     ⚠ 方方家同时带着械斗（传动 1）：洗过之后再位移一次，两条都是"回合开始时"改顺序，
        顺序由引擎按 speed 排（eachEvent 里那句 speedSort），不是我们定的。 */
  rocoModifyMoveCost(battle, pokemon, move, cost) {
    if (!pokemon || !pokemon.moveSlots || !move) return cost;
    if (!this.rocoOn(pokemon)) return cost;   /* 关着 ⇒ 洛克的价账不在，那一笔折扣也不在（this = 数据对象本身） */
    if ((move.id || "") === "jueneng") return cost;
    /* 非聚能那几格的下标（聚能永远是补在末尾那一格，不参与"4 号位"这一说） */
    const order = pokemon.moveSlots.filter((s) => s && s.id !== "jueneng").map((s) => s.id);
    if (order.indexOf(move.id) !== 3) return cost;
    /* 自己就夹一层下限：rocoenergy 末尾那句 `c === 0 ? 0 : clampCost(c)` 是**旧口径留下的洞**
       （湿润印记 -1 把 1 费的招算成 0 就免费了），我不能把 -4 交给它去兜，
       否则 4 号位直接变成免费格 —— 百科说的是"能耗-4"，不是"这格不要能量"。 */
    return Math.max(1, cost - 4);
  },
}
