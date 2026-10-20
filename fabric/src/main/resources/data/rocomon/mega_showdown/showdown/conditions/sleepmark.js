{
  name: "Sleep Mark",
  /* 睡眠印记（甲方 2026-09-30 口径「下一个回合不能动，无法叠加」）：
     不走原生 slp 的随机 1-3 回合、也不做"醒来"播报 —— 睡一回合，下一回合就正常行动。
     和麻痹同一套 armed 记账：施加发生在回合内，被施加的那只这回合可能已经动过了，
     直接拦就会把「下回合」读成「本回合」，所以回合末才把它拨成生效。 */
  markPolarity: "negative",
  markKind: "debuff",     /* 词条 1013：减益不参与 3010 的 1正1负，各自独立可共存 */
  markMaxStacks: 1,

  /* 一次给几层、给完是多少层：层数写在招式上（rocoMarkStacks），印记自己一次算完。
     为什么必须一次算完 —— Cobblemon 每收到一条 -sidestart 就让战斗停 2 秒
     （SideStartInstruction → dispatchWaiting(2.0f)），旧写法一层一行，霜降 4 层停 8 秒、
     引燃 10 层停 20 秒。总层数写在行尾交给 Java（ShowdownLogParser 读第 4 段赋值）。 */
  markStackTotal(sourceEffect, current) {
    const cap = this.markMaxStacks || 99;
    const want = (sourceEffect && sourceEffect.rocoMarkStacks) || this.markTakeoverStacks || 1;
    return Math.min(cap, (current || 0) + want);
  },

  onSideStart(side, source, sourceEffect) {
    /* 词条 1013/3010：互斥只管印记那一类。减益（灼烧/中毒/冻结/引电/萌化/麻痹/睡眠）
       既不被踢掉，也不占印记的极性槽。 */
    /* 闸=关 ⇒ 一枚洛克的印记/减益都不许落地（甲方 2026-10-05 那句「关=全部还原」里
       唯一没跟闸的那一格：改道与胶囊跟着闸了，落印没跟）。判定只问那一座桥
       （0.4.120 那座，唯一出处），桥断=默认开着，与那座桥自己那条 `!== false` 同一侧；
       这里不留第二份口径（铁律 #38）。返回 false ⇒ 引擎自己把这一格摘掉
       （sim/side.js:238 singleEvent("SideStart") 假 ⇒ delete + 不发播报）。 */
    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (gateNow && gateNow.exists && typeof gateNow.rocoOn === "function"
        && gateNow.rocoOn() === false) return false;
    if (this.effect.markKind === "mark") {
      for (const id in side.sideConditions) {
        const other = this.dex.conditions.getByID(id);
        if (other.id !== this.effect.id && other.markKind === "mark"
            && other.markPolarity === this.effect.markPolarity) side.removeSideCondition(other.id);
      }
    }
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, 0);
    this.effectState.armed = 0;
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
  },

  onSideRestart(side, source, sourceEffect) {
    /* 已经有一层：不叠层，只把"下回合生效"重新排一次。 */
    /* 闸=关 ⇒ 一枚洛克的印记/减益都不许落地（甲方 2026-10-05 那句「关=全部还原」里
       唯一没跟闸的那一格：改道与胶囊跟着闸了，落印没跟）。判定只问那一座桥
       （0.4.120 那座，唯一出处），桥断=默认开着，与那座桥自己那条 `!== false` 同一侧；
       这里不留第二份口径（铁律 #38）。返回 false ⇒ 引擎自己把这一格摘掉
       （sim/side.js:238 singleEvent("SideStart") 假 ⇒ delete + 不发播报）。 */
    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (gateNow && gateNow.exists && typeof gateNow.rocoOn === "function"
        && gateNow.rocoOn() === false) return false;
    this.effectState.armed = 0;
    return false;
  },

  /* 和原生 slp 同一档优先级：压过绝大多数 BeforeMove 钩子，先睡住再谈别的。 */
  onBeforeMovePriority: 10,
  onBeforeMove(pokemon, target, move) {
    if (!this.effectState.armed) return;
    /* 播报沿用引擎的 "slp" 口径（原生睡眠就是 add('cant', pokemon, 'slp')），
       这样不用给客户端添新键，文本也对得上"睡着了"。真正的来源看印记行那枚 chip。 */
    this.add("cant", pokemon, "slp");
    return false;
  },

  onSideResidualOrder: 26,
  onSideResidualSubOrder: 21,
  onSideResidual(side) {
    if (this.effectState.armed) {
      side.removeSideCondition(this.effect.id);
      return;
    }
    this.effectState.armed = 1;
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
