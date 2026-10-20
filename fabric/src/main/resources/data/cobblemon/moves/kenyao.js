{
  name: "Kenyao",
  /* 洛克百科 skill_000632「啃咬」（攻击 / 虫系）：造成物伤，1连击，本技能会受奉献影响，每被影响1次，能耗永久+1。 */
  desc: "啃咬（洛克王国）：造成物伤，1连击，本技能会受奉献影响，每被影响1次，能耗永久+1。",
  shortDesc: "造成物伤，1连击，本技能会受奉献影响，每被影响1次，能耗永久+1。",

  /* 洛克没有命中检定 —— 命中/闪避已经从战斗里移除，A 族一律必中。 */
  accuracy: true,
  basePower: 40,
  category: "Physical",
  pp: 15,
  priority: 0,
  /* 百科原文写「1连击」，段数直接给引擎的 multihit。 */
  multihit: 1,
  /* 能耗照抄百科 energy 字段，别掉进通用公式（那条只看威力/命中）。 */
  rocoEnergy: 0,
  rocoBattleSide: "both",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
  rocoSkill: "skill_000632",
  /* 洛克没有免疫 —— 官方克制表里不存在 0 倍格。这句同时也是保命：引擎的
     hitStepTypeImmunity 会拿招式系别去跑 runImmunity，而 runImmunity 只认它自己那张
     dex.data.TypeChart 里的系别名（sim/dex-data.js 的 isName 还要求首字母大写），
     roco* 不在里面时不是「按等倍算」而是直接 throw，战斗里就变成玩家看到的红字。
     真正按 3x/2x/1x 打的那步在 getEffectiveness，走 MSD 合并进来的 typecharts。 */
  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocobug",

  /* 百科原文「造成物伤，1连击，本技能会受奉献影响，每被影响1次，能耗永久+1。」+ 词条 1009：这条就是「啃咬 / 虫群」里的那一条。
     奉献的账存在阵营那一侧，加成每次出手**现读**（不缓存 —— 中途被补了一点都要立刻算对）。
     ⚠ 消费侧一律问账本那两颗辅助（`fxBonus` = 点数 × 该档系数），**不直接摸 fx 袋**：
       袋里从 2026-10-16 起存的是**点数**（每型几点），系数只有一个出处 = 账本的 `fxCoef`；
       直接摸袋子会把「1 点」当「1 点威力」用（旧口径两者数值相同 ⇒ 这处错不会自己报出来）。
     ⚠ 也别读 effectState：存储对象没有它（铁律 #36，读错恒 0 且不报错）。 */
  rocoFengxianUser: true,
  /* 百科那句「每被影响1次，能耗永久+1」= 甲方 2026-10-04 定的口径：**每给一点奉献，
     这一招的能耗永久 +1**（跟的是「给过几点」那本账，不是当前点数 ⇒ 驱散不退价）。
     这里只报一个数：记帐在 fengxianmark 的 fxRiseNote（给点那一刻按整队扫），
     算价在 rocoenergy.moveCost（它读 pokemon.m.fxRise 加到基价上）。
     ⚠ 这本 fxRise 与奉献那本 fx.cost 是**两本账**（任务书 §十四）：一本是永久涨价、一本是即时减免。 */
  rocoFengxianRise: 1,
  basePowerCallback(pokemon, target, move) {
    const fx = pokemon.side.battle.dex.conditions.get("fengxianmark");
    return 40 + (fx.exists ? fx.fxBonus(pokemon.side.battle, pokemon, "power") : 0);
  },
  onModifyMove(move, attacker) {
    const battle = attacker.battle;
    const fx = battle.dex.conditions.get("fengxianmark");
    if (!fx.exists) return;
    /* 吸血这一档是**这一发**的临时效果（任务书 §四：按这一发实际造成的总伤害算回复，
       不是按段各吸一次、也不是永久 buff）⇒ 走 rocogain 那颗 once 账，与跨回合那本分开。 */
    const drain = fx.fxBonus(battle, attacker, "lifesteal");
    if (drain) {
      const g = battle.dex.conditions.get("rocogain");
      if (g.exists && g.addDrainOnce) g.addDrainOnce(battle, attacker, drain);
    }
    /* ⚠ 这里**不许**再写 `move.multihit`（甲方 2026-10-16 第 4 步「三处同改，定一处为准」）：
       段数全工程只由 `conditions/rocogain.js` 的 `onModifyMove` 落笔，奉献那一档由它现读
       `fengxianmark.fxBonus(battle, pokemon, "combo")`（认 `rocoFengxianUser` 这一栏把关）。
       旧写法是 `move.multihit += combo` 长在本招上，而 rocogain 那颗求和读的就是这个字段
       ⇒ 两条并行路谁都能再 +1 一次；引擎在 `sim/battle-actions.js:1099` 只读一次段数，
       叠了不会报错，只会多打几发。威力那一格走 basePowerCallback、能耗走 rocoModifyMoveCost，
       都不碰段数。 */
  },
  /* 「能耗−2」那一档改的是这一招的价格，不是威力/段数，所以落在 rocoenergy 的算价链上：
     它遍历阵营的侧条件、挨个问 rocoModifyMoveCost（和特性改价那一条同一个键名，方向都是
     能量问条件，不是条件去改能量表），fengxianmark 只回一个加数。 */
}
