{
  name: "Beimin",
  /* 悲悯（洛克王国世界 skill_000059，恶魔狼 emolang）：
     百科原文「己方队伍中每有1只力竭的精灵，自己获得双攻+30%。」 */
  num: -20261004,
  rating: 4,
  desc: [
    "Compassion (Roco Kingdom, skill_000059): for each fainted ally in this side's party,",
    "this Pokemon's Attack and Special Attack are raised by 30% (additive per fainted,",
    "the same linear scale the rest of the port uses for +N% effects).",
    "Cobblemon system: instead, each fainted ally raises this Pokemon's Attack and Special Attack",
    "by one stage (native boost ladder, +1 stage = x1.5); the count is recomputed on entry.",
  ],
  shortDesc: "Roco system: +30% Atk/SpA per fainted ally in the party. Cobblemon system: +1 stage to own Atk/SpA per fainted ally, recomputed when this Pokemon enters the field.",
  rocoBattleSide: "both",  /* 队友倒下 ⇒ 双攻涨：两套玩法都有这一格，只是**币种不同**（开着 = 词条那句 +30% 乘子，关着 = 原生段位一层） */
  rocoNativeDesc: true,    /* 2026-10-13：两侧不再是同一句效果 ⇒ 关着时屏上换第二句介绍 */

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  /* 判定只问那一座桥（0.4.120 唯一出处；桥断 = 默认开着 ⇒ 走百科那句乘子那一档）。
     ⚠ `this` 有两种：`on*` 处理器里的 `this` 是事件代理 ⇒ 写 `this.effect.xxx(…)`；
     而这些辅助函数是被 `this.effect.<辅助>(…)` 调进来的，函数里面的 `this` 就**是**数据对象
     本身 ⇒ 里面只能写 `this.rocoOn(…)`（写 `this.effect.` 是 TypeError，不是静默）。 */
  rocoOn(pokemon) {
    const battle = pokemon && pokemon.battle;
    if (!battle) return true;
    const gateNow = battle.dex.conditions.get("rocoenergy");
    return !gateNow || !gateNow.exists || typeof gateNow.rocoOn !== "function" || gateNow.rocoOn() !== false;
  },

  /* 数的是**整队**（side.pokemon），不是场上：battle.js:1124 那句 `side.pokemon.filter(p => !p.fainted)`
     就是引擎自己数活人的式子，这里取反。⚠ 铁律 #33：辅助函数从 this.effect.<辅助>(…) 调、
     上下文当参数递进去 —— 处理器里的 this 是事件代理，没有这些函数的镜像。
     ⚠ 永远不许按"第几格"取：`switchIn` 会**交换** `side.pokemon[]` 与 `position`
     （sim/battle-actions.js:190-194，_probe/gw_stage_boost_seam_probe.js D3 量到）。 */
  faintedAllyCount(pokemon) {
    const list = (pokemon.side && pokemon.side.pokemon) || [];
    let n = 0;
    for (const p of list) if (p && p.fainted) n++;
    return n;
  },

  /* 关着那一侧 = 段位（甲方 2026-10-13 那句「每有1只力竭的精灵，自己获得双攻各加一层」）。
     为什么挂在 `onSwitchIn` 而不是"力竭那一刻"：`Battle#boost` 对**板凳上**那只直接
     `return false`（sim/battle.js:1595，探针 D3a 读到 返回值=false / boosts 不动），
     而 `onAllyFaint` 这一族在这份引擎里**结构上收不到**（`pokemon.js:427 alliesAndSelf()`
     → `side.js:193 allies()` 只留"活着且在场"的那几只，探针 C2 读数 `[]`）
     ⇒ 入场重算是今天唯一可靠的触发点。首发也走这一支（探针 C9：一次入场恰好一次）。
     ⚠ 这是**重算**不是累加：`switchIn` 里那句 `oldActive.clearVolatile()`（探针 D1 量到
     "下场那只 atk=0"）会把段位清掉，所以换出去再换回来仍然回到同一个 n、不会叠第二层。 */
  onSwitchIn(pokemon) {
    if (this.effect.rocoOn(pokemon)) return;
    const n = this.effect.faintedAllyCount(pokemon);
    if (n <= 0) return;
    this.boost({ atk: n, spa: n }, pokemon, pokemon, this.effect);
  },

  /* 开着那一侧 = 百科那句乘子（+30%/只，线性同斜率：1 只=×1.3、2 只=×1.6）。
     ⚠ 现在**必须**先问闸：关着时段位与乘子不能同时给（两份账会把同一格"力竭数"记两次）。
     缝 = ModifyAtk / ModifySpA（getStat 里动态拼出来的那道，sim/pokemon.js getStat）。
     参数形状与"进不进伤害"都是量的：_probe/gw_ability_seams.js ④ 读到 getStat(atk)=512（挂 ×2 的 spy），
     而 #174 结案那条（_probe/gw_damage_seam_probe3.js）量的是**面板缝也进伤害**，
     所以只挂这两条就够，不再叠 ModifyDamage（两条一起挂 = 乘两次，那条探针同样量过）。 */
  onModifyAtk(atk, pokemon) {
    if (!this.effect.rocoOn(pokemon)) return;
    const n = this.effect.faintedAllyCount(pokemon);
    if (n <= 0) return;
    return this.chainModify(10 + 3 * n, 10);
  },
  onModifySpA(spa, pokemon) {
    if (!this.effect.rocoOn(pokemon)) return;
    const n = this.effect.faintedAllyCount(pokemon);
    if (n <= 0) return;
    return this.chainModify(10 + 3 * n, 10);
  },
}
