{
  name: "Keqiu",
  /* 渴求（洛克王国世界 skill_000058，恶魔叮 / 叮叮恶魔两家）：
     百科原文「入场时获得50%吸血。」—— 这条就是 rocogain 那条底座注释里点名等着的载体。 */
  num: -20261004,
  rating: 4,
  desc: [
    "Craving (Roco Kingdom, skill_000058): on entering the field this Pokemon gains 50% lifesteal.",
    "The account lives on the Pokemon (pokemon.m.rocoDrain) and rocogain clears it on switch-out,",
    "so every entry re-applies it and it never leaks to the next Pokemon in the slot.",
  ],
  shortDesc: "On switch-in: gain 50% lifesteal until this Pokemon leaves the field.",
  rocoBattleSide: "both",  /* 吸血走 rocogain 那本自己记的账，同样不是洛克的印记 */
  rocoNativeDesc: true,    /* 甲方 2026-10-11「补第二句」：关着那一档是**当场结算**，介绍不能还说「入场时」 */

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  /* 时刻 = onStart，不是 onBegin 也不是 onSwitchIn 两个都写：
     _probe/gw_ability_seams.js ① 量到这份引擎上 onBegin **一次都不跑**，
     而 onStart 与 onSwitchIn **各跑一次** ⇒ 两个都写就是把同一笔记两遍。
     账写在 pokemon.m.rocoDrain（rocogain 的持续吸血那格），结算由 rocogain 的
     onAfterMoveSecondarySelf 走 move.totalDamage —— 特性自己不动血，只登记比例。
     调法照铁律 #33：数据对象上的辅助函数从 this.effect.<辅助>(…) 那一侧调，
     要用的上下文当参数递进去（处理器里的 this 是事件代理，没有这些函数的镜像）。 */
  onStart(pokemon) {
    const battle = pokemon.battle || this.battle;
    /* 闸=关 ⇒ 这本洛克的跨回合吸血账一格都不许写，改走下面那条"当场结算"（甲方 2026-10-11 ①
       给的是同一个 50%，两边只是**记账方式**不同：洛克的账本 `rocogain` 在原生对局里不存在）。 */
    if (!this.effect.rocoOn(pokemon)) return;
    const gain = battle.dex.conditions.get("rocogain");
    if (!gain.exists) return;
    gain.setDrain(battle, pokemon, 50);
  },

  rocoOn(pokemon) {
    const battle = pokemon && pokemon.battle;
    if (!battle) return true;
    const gateNow = battle.dex.conditions.get("rocoenergy");
    return !gateNow || !gateNow.exists || typeof gateNow.rocoOn !== "function" || gateNow.rocoOn() !== false;
  },

  /* 关着那一档：同一句「吸血 50%」，但按原生那一族的做法当场结算 —— 读 move.totalDamage、
     走 battle.heal（与 rocogain 那颗底座逐字同一条算式，所以两种玩法的回复数一模一样；
     参数顺序 (damage, source, target, move) 是 _probe/gw_ability_p3_seams.js 量的，
     落点在**出手方**这一侧 ⇒ 必须是 …Self，挂 …Secondary 那种 target=守方 的收不到）。 */
  onAfterMoveSecondarySelf(source, target, move) {
    if (!source || !move || move.category === "Status") return;
    if (this.effect.rocoOn(source)) return;
    const total = move.totalDamage || 0;
    if (total <= 0) return;
    const amount = Math.floor(total * 0.5);
    if (amount <= 0) return;
    this.heal(amount, source, source, move);
  },
}
