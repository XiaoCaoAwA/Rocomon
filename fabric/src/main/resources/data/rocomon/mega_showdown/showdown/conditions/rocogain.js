{
  name: "Roco Gain",
  /* 增益底座（#133 吸血 / #134 连击数）。词条 1012 明写增益「不包括类型为印记的效果」，
     所以这两条**不许进 MarkCatalog** —— 挂进去会被印记的 1正1负互斥踢掉真印记。
     装法和 rocoenergy 同一个「系统底座」套路：scripts/pokemon.js 的 getMoveRequestData
     在生成第一份 request 前把它装上两侧，玩家看不见它，它只提供账本 + 两条引擎缝。

     吸血（词条 1029「造成伤害时，根据吸血比例和造成伤害值，回复生命」）：
       缝 = onAfterMoveSecondarySelf（sim/battle-actions.js:683，这是引擎里唯一挂在
       **攻击方**身上的「我这招打完了」事件；被守住/miss 在 runMove 里就 return 了，
       根本到不了这里，所以 miss/守住不回是引擎白送的）+ move.totalDamage
       （:1097 清零 / :1222 逐击累加，事件触发时已经是整招、所有目标加起来的总账，
       打死对面也算在内 —— 总账就是实际打出去的那些）。

     连击数（词条 3005「改变连击次数，仅对有连击的技能生效」）：
       缝 = runEvent("ModifyMove")（:574），改完 move.multihit 之后
       hitStepMoveHitLoop 在 :1099 现读它定段数。官方先例是 abilities.js 的 skilllink。
       「仅对有连击的技能生效」= multihit 缺失的招一律不碰（连 +N 也不给）；
       原生那种 [2,5] 数组段数的也不碰（洛克的连击招全是固定段数，数组语义轮不到我们改）。 */
  effectType: "SideCondition",

  /* ================= 吸血 =================
     账本分两笔（roadmap §3 定的两种寿命）：
       pokemon.m.rocoDrain      持续比例（渴求「入场时获得50%吸血」那档），下场/换人才清
       pokemon.m.rocoDrainOnce  本次攻击比例（「本次攻击吸血100%」那档），结算完就清
     两笔同时存在时相加结算 —— 官方没写叠加规则，取「两笔账各自成立」的自然读法，
     是假设值，等甲方原文。 */
  getDrain(pokemon) {
    return pokemon.m.rocoDrain || 0;
  },

  setDrain(battle, pokemon, pct) {
    pokemon.m.rocoDrain = Math.max(0, pct);
  },

  getDrainOnce(pokemon) {
    return pokemon.m.rocoDrainOnce || 0;
  },

  addDrainOnce(battle, pokemon, pct) {
    pokemon.m.rocoDrainOnce = this.getDrainOnce(pokemon) + Math.max(0, pct);
  },

  onAfterMoveSecondarySelf(source, target, move) {
    if (!source || !move || move.category === "Status") return;
    const drain = this.effect.getDrain(source) + this.effect.getDrainOnce(source);
    source.m.rocoDrainOnce = 0;
    if (drain <= 0) return;
    const total = move.totalDamage || 0;
    if (total <= 0) return;
    const amount = Math.floor((total * drain) / 100);
    if (amount <= 0) return;
    /* 走 battle.heal 让客户端血条自己同步（和能量同一套：不自己拼包）。
       事件处理器里 this 就是 Battle 本身（bestpartner.js 同一条注释）。 */
    this.heal(amount, source, source, move);
  },

  /* ================= 连击数 =================
     四种来源分开记账（roadmap §3，别混成一个）：
       pokemon.m.rocoCombo            actor ±N（「自己获得连击数+3」那档，下场清 —— 官方没写
                                      寿命，取和增益/段位同一条下场线，是假设值，等甲方原文）
       pokemon.m.rocoMoveCombo[id]    本技能永久 +N（「每次使用后，本技能连击数永久+1」，
                                      明写永久 —— 下场也不清）
       pokemon.m.rocoComboDouble      本次翻倍（连续爪击的应对分支），用掉即清，下场也清
       pokemon.m.rocoComboFixed       全场固定为 N（无差别过滤/强制过滤，特性批次再挂）：
                                      刻在任何一只在场精灵身上就全场生效，人走了自然失效
     另有**第五种加数不在本颗记账**：奉献的 `combo` 那一档住在阵营的 `fengxianmark` 账上
       （队伍级资源，换宠不带走），本颗只在求和最后现读它（`fengxianCombo`）——
       在这里再存一份就把一本队伍账拆成了两本，顶格/驱散/同步全都要各写一遍。 */
  getCombo(pokemon) {
    return pokemon.m.rocoCombo || 0;
  },

  addCombo(battle, pokemon, n) {
    pokemon.m.rocoCombo = this.getCombo(pokemon) + n;
  },

  getMoveCombo(pokemon, moveid) {
    return (pokemon.m.rocoMoveCombo || {})[moveid] || 0;
  },

  addMoveCombo(battle, pokemon, moveid, n) {
    if (!pokemon.m.rocoMoveCombo) pokemon.m.rocoMoveCombo = {};
    pokemon.m.rocoMoveCombo[moveid] = this.getMoveCombo(pokemon, moveid) + n;
  },

  setComboDouble(pokemon) {
    pokemon.m.rocoComboDouble = true;
  },

  fixedCombo(battle) {
    for (const side of battle.sides) {
      for (const p of side.active) {
        if (p && p.hp && p.m.rocoComboFixed) return p.m.rocoComboFixed;
      }
    }
    return 0;
  },

  /* 奉献那一档（`combo`）的连击加数 —— **现问账本，不在这里抄系数**。
     ⚠ 只有百科那条招自己写了"本技能会受奉献影响"（`rocoFengxianUser`）才领这一笔：
       词条 1009 的原话是「使己方队伍中所有的「啃咬」和「虫群」技能获得奉献对应的强化效果」，
       点名的是**两类技能**，不是"持有奉献那一侧的所有连击招"。少这一道闸，撕咬/虫群过境
       那些原生段数就会平白跟着队伍资源涨 —— 那是改别人的连击系统，不是补奉献。 */
  fengxianCombo(battle, pokemon, move) {
    if (!move || !move.rocoFengxianUser || !pokemon) return 0;
    const fx = battle.dex.conditions.get("fengxianmark");
    return fx.exists && fx.fxBonus ? fx.fxBonus(battle, pokemon, "combo") : 0;
  },

  /* ============ 段数的唯一落笔处（甲方 2026-10-16 第 4 步「三处同改，定一处为准」）============
     真引擎里一次出手有三段代码能碰到 `move.multihit`（现读 `_probe/sdmsd120/sim/`）：
       · `sim/battle-actions.js:552` `singleEvent("ModifyMove", move, …)` —— 招式自带那份**先**跑
         （撕咬/变肤那类把 `spec.combo` 落在 `rocofx.preMove` 里，就是这一段）；
       · `sim/battle-actions.js:574` `runEvent("ModifyMove", pokemon, …)` —— 到阵营的 sideConditions
         （`sim/battle.js:740` 把 target 换成 `pokemon.side`，:750 `findSideEventHandlers` 捞出本颗），
         所以**这一颗最后跑**；
       · `sim/battle-actions.js:1099` `targetHits = move.multihit || 1` —— 在连击循环之前只读一次，
         :1134 `move.hit = hit` 是引擎自己那份逐击计数（谁都不许碰）。
     ⇒ 前一格写的段数这一格读得回来（不会丢），但也正因为两处吃的是同一个字段，
       **两处都写就是两处都加**。奉献那一档原先住在招式自己的 `onModifyMove` 里
       （`move.multihit += fxBonus("combo")`），与本颗的 actor 账（`rocoCombo`/`rocoMoveCombo`）
       是两条并行路 ⇒ 从这一版起并成一条：招式侧不再碰 multihit，奉献的加数在本颗的求和里现读。
     ⚠ 因此"能不能吃到这一笔"取决于本颗已装在两侧（`scripts/pokemon.js:27` 的 `installBothSides`）——
       这条前提由 Node 台那条判据钉着，不许靠"底座应该装过了"。 */
  onModifyMove(move, pokemon) {
    if (!move || typeof move.multihit !== "number") return;
    /* 固定压过一切修正（「固定为 2」就是 2，不问你之前叠了什么）。
       固定路径不消费翻倍标记：这次根本没按翻倍算，标记留到下一次。
       ⚠ 它同样不吃奉献那一档 —— 这是"固定压过一切"的原口径，本轮不放宽（今天没有任何载体写
       `rocoComboFixed`，所以这一支改不了任何现读数）。 */
    const fixed = this.effect.fixedCombo(pokemon.battle);
    if (fixed > 0) {
      move.multihit = fixed;
      return;
    }
    let hits = move.multihit + this.effect.getCombo(pokemon) + this.effect.getMoveCombo(pokemon, move.id);
    if (pokemon.m.rocoComboDouble) {
      hits *= 2;
      pokemon.m.rocoComboDouble = false;
    }
    /* 奉献那一档排在翻倍**之外**：`rocoComboDouble` 翻倍的是"自己的连击数增益"（词条 3005 那一族，
       长在 actor 身上），而词条 1009 给的是"这条技能因队伍资源而强化"（长在技能身上）⇒
       把队伍资源乘进个人增益的翻倍里，是把两本账乘成一笔。今天只有 `rocofx` 的 `comboActor`
       会写 actor 那一格、没有载体写翻倍，所以这一句不动任何现读数，是留给"哪天补连续爪击"的形状。 */
    move.multihit = Math.max(1, hits + this.effect.fengxianCombo(pokemon.battle, pokemon, move));
  },

  /* 下场线：持续吸血、actor 连击数、没用完的翻倍都清；「本技能永久 +N」明写永久，不清。 */
  onSwitchOut(pokemon) {
    pokemon.m.rocoDrain = 0;
    pokemon.m.rocoDrainOnce = 0;
    pokemon.m.rocoCombo = 0;
    pokemon.m.rocoComboDouble = false;
  },

  installBothSides(battle, source) {
    for (const side of battle.sides) {
      if (!side || side.sideConditions.rocogain) continue;
      side.addSideCondition("rocogain", source);
    }
  },

  /* 不发 -sidestart：这是系统底座，不是玩家看得见的印记（同 rocoenergy.onSideStart）。 */
}
