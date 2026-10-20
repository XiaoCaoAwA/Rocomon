{
  name: "Anmian",
  /* 安眠（洛克王国世界 skill_000190，睡铃雪影娃娃 = 雪影娃娃 xueyingwawa 的 shuiling 形态）：
     百科原文「王国入夜后，进入战斗时获得全技能能耗+2，回合结束时自己回复5%生命和1能量。」
     ⚠ name 必须 ASCII 且 toID(name) == 文件名（铁律 #6 同一条口径）。 */
  num: -20261013,
  rating: 4,
  desc: [
    "Anmian (Roco Kingdom, skill_000190): if the kingdom is in night-time when this Pokemon enters",
    "the battle, every move it carries costs 2 more energy, and at the end of each turn it recovers",
    "5% of its max HP and 1 energy.",
    "「入夜」is a world fact the Showdown realm cannot see, so Java pushes it over the same bridge",
    "that carries the battle-system switch; this file only asks rocoenergy.rocoNight().",
    "With the Roco battle system OFF the energy halves (the +2 and the +1) do not exist, so the",
    "night-gated heal is all that remains — see rocoNativeDesc / the .native.desc key.",
  ],
  shortDesc: "If it is night when this Pokemon enters the battle: all its moves cost +2 energy, and it recovers 5% max HP and 1 energy at the end of each turn.",
  rocoBattleSide: "roco",  /* 「全技能能耗+2」走 rocoModifyMoveCost 那本能量价账、「回复1能量」走 rocoenergy.addEnergy ⇒ 两本都是洛克的账（回血那笔两边都成立，但整枚特性的主收益在洛克侧）；关着玩法只剩回合末回血，所以它有第二句介绍 */
  rocoNativeDesc: true,    /* 关着时屏上换 `cobblemon.ability.anmian.native.desc` 那一句（那句只讲回血，不提能耗 —— 见下面 onResidual 那一段） */

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  /* 「进入战斗时」= **入场那一刻的快照**，之后整场都按那次算（词条写的是"进入战斗时获得"，
      不是"只要现在是夜里"）。这与 秋收「处于…时」那条**活判据**方向相反 ⇒ 两份判据各钉一条正的、
      一条反的（Node 台 AM 组：夜里入场→白天换回再入场 ⇒ 罚单要掉；白天入场→夜里不换宠 ⇒ 不许凭空涨）。
      ⚠ 只挂 onSwitchIn、**不挂 onStart**：_probe/gw_ability_p3_seams.js 量到一次入场两颗各跑一次
        （写两遍 = 同一笔记两遍），而 onStart 还会在**中途换特性**那一刻再跑一次（sim/pokemon.js:1527-1529），
        词条说的是「进入战斗时」⇒ 与 0.4.212 那颗 抓到你了 同一形状。
      ⚠ 快照两种值都要写（夜里 true / 白天 false）：只写 true 就是"换回来还是上一次的夜"。 */
  onSwitchIn(pokemon) {
    const battle = pokemon.battle || this.battle;
    pokemon.m.rocoNightAtEntry = this.effect.night(battle);
    /* 甲方 2026-10-13 两句，一句一个坑：
       ①「秋收和安眠特性没有汉化（对战播报）」⇒ 屏上那句中文播报的唯一通路是一条
          |-ability| 机器行（引擎不为 onSwitchIn 补它）。缝与 zhuomicang.js:94 / qiushou.js
          同一条：AbilityInstruction → broadcastAbility → battleLang("ability.generic",
          第1段那只的名字, 第3段原文) ⇒ 屏上中文，**零 Java**。
       ②「游戏明明才七点怎么触发了」⇒ 上一版把那句写成**无条件**发（注释里还自我安慰
          「白天播的是按白天算」），于是白天入场也喊「安眠发动了！」—— 而真效果那两本账
          （`rocoModifyMoveCost` 的 +2、`onResidual` 的回血+1能量）**都排在下面那个快照
          那一问之后 return** ⇒ 白天 = 一格都不多给。日志实证：23:51 / 23:52 两场都报
          `入夜=false`，而屏上那句照样出现 = 播了谎，正是他报的形状。
       ⇒ 那句**只在快照为真时发**：不发动就不该播（「发动了」三个字本身就是判据）。
       ⚠ `pokemon` 不需要为 null 兑：引擎逐只调 onSwitchIn 时递的就是 this 自己，
          而上面那行快照先触到 `pokemon.m` —— 要兑也轮不到这一句。 */
    if (pokemon && pokemon.m.rocoNightAtEntry) {
      this.add("-ability", pokemon, "特性发动了");
    }
  },

  /* 世界那一侧的「入夜」= `World.isNight()`，由 `RocoGateSync` 每场推一行
     `>eval globalThis.__gbRocoNight=<true|false>` 进引擎 realm（通道两端与 0.4.120 那座桥同一条）。
     ⚠ 判定只问 `rocoenergy.rocoNight()` 那一颗函数，不许在这份文件里再读一次那个全局（第二本账必漂）；
     ⚠ 桥断 ⇒ false = 什么都不多给（那颗布尔的默认值故意站「不是」那一侧，与总闸相反）。 */
  night(battle) {
    if (!battle || !battle.dex) return false;
    const env = battle.dex.conditions.get("rocoenergy");
    return !!(env && env.exists && typeof env.rocoNight === "function" && env.rocoNight());
  },

  rocoOn(pokemon) {
    const battle = pokemon && pokemon.battle;
    if (!battle) return true;
    const gateNow = battle.dex.conditions.get("rocoenergy");
    return !gateNow || !gateNow.exists || typeof gateNow.rocoOn !== "function" || gateNow.rocoOn() !== false;
  },

  /* 「全技能能耗+2」走现成的那条「能量问特性」缝（0.4.107，实测 _probe/gw_ability_seams.js ⑥：
     不挂 5、挂上 7）⇒ 不另开第二本价账。号位不参与（词条说的是"全技能"）。
     ⚠ 聚能那一格跳过：它是回能那一格，罚它等于把"没能量就打不出招"变成永久锁死。
     ⚠ 这里的 `this` 是**这份数据本身**（rocoenergy 直接拿数据对象调 `ab.rocoModifyMoveCost(...)`），
       所以写 `this.rocoOn(...)` 而不是 `this.effect.rocoOn(...)`（铁律 #33 反着那一面，
       liuxuesheng.js 顶上写过一次，别再改回去）。
     ⚠ 夹上下限由调用方的 clampCost 兜，这里不自己 Math.min（第二本账）。 */
  rocoModifyMoveCost(battle, pokemon, move, cost) {
    if (!move || (move.id || "") === "jueneng") return cost;
    if (!this.rocoOn(pokemon)) return cost;
    if (!pokemon.m.rocoNightAtEntry) return cost;
    return cost + 2;
  },

  /* 「回合结束时自己回复5%生命和1能量」：时刻 = onResidual（`sim/battle.js:2406 residualEvent("Residual")`
     → `:322 findPokemonEventHandlers(active, "onResidual", "duration")`，官方 `data/abilities.js` 里
     五处 `onResidual(pokemon)` 同形，包括 `if (!pokemon.hp) return;` 那一支）。
     ⚠ 那 1 点能量是**洛克的账** ⇒ 只在开着那一档给（关着时 EnergySync 整条不发，给了一格屏上也读不到，
        而它会在 Java 侧留下一个没人看见的数 = 第二本账的形状）；回血两档都给，与 渴求 那格
        「同一个收益、两本记法」是同一口径。
     ⚠ 加能量只走 `rocoenergy.addEnergy`（它内部 `setEnergy` 会 emit + 夹上限），
        **不许**直写 `pokemon.m.rocoEnergy`（绕过 emit = 客户端那一格停在旧数上）。 */
  onResidual(pokemon) {
    if (!pokemon.hp) return;
    if (!pokemon.m.rocoNightAtEntry) return;
    /* 基数用 maxhp 而不是 baseMaxhp —— 与 poisonmark.js / toxicmark.js 那句「萌化退化后卡片上限会掉，
       扣血要跟着当前上限走」同一条口径（回血这一侧同理：上限掉了，5% 也该跟着掉）。 */
    const amount = Math.floor(pokemon.maxhp * 0.05);
    if (amount > 0) this.heal(amount, pokemon, pokemon, this.effect);
    if (!this.effect.rocoOn(pokemon)) return;
    const battle = pokemon.battle || this.battle;
    const energy = battle.dex.conditions.get("rocoenergy");
    if (!energy.exists || typeof energy.addEnergy !== "function") return;
    energy.addEnergy(battle, pokemon, 1);
  },
}
