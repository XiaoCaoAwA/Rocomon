{
  name: "Sprout Mark",
  /* 萌芽印记（词条 3012）：获得增益时，会额外获得1层。 */
  /* 归属：**跟个体不跟槽**（甲方 2026-10-02 定的双轨，1019/3020/830016 那三枚才跟槽）。
     搬运由底座 rocomarkfollow 负责。⚠ 本行原来写的是「挂在槽位上，下场不消失、由换上场的精灵继承」，
     那是词条 3010 的旧结案、已被甲方推翻 —— 留着会误导下一个人（同 poisonmark 文件头那条自白）。 */
  markPolarity: "positive",
  markKind: "mark",         /* 词条 3010：这一类才守「最多 1 正 + 1 负」 */
  markMaxStacks: 99,
  markWikiId: "830124",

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
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
  },

  onSideRestart(side, source, sourceEffect) {
    /* 闸=关 ⇒ 一枚洛克的印记/减益都不许落地（甲方 2026-10-05 那句「关=全部还原」里
       唯一没跟闸的那一格：改道与胶囊跟着闸了，落印没跟）。判定只问那一座桥
       （0.4.120 那座，唯一出处），桥断=默认开着，与那座桥自己那条 `!== false` 同一侧；
       这里不留第二份口径（铁律 #38）。返回 false ⇒ 引擎自己把这一格摘掉
       （sim/side.js:238 singleEvent("SideStart") 假 ⇒ delete + 不发播报）。 */
    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (gateNow && gateNow.exists && typeof gateNow.rocoOn === "function"
        && gateNow.rocoOn() === false) return false;
    if (this.effectState.stacks >= this.effect.markMaxStacks) return false;
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, this.effectState.stacks);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
    return true;
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },

  /* 词条 3012 原文：「获得增益时，会额外获得1层。」
     ⚠ 2026-10-03 改挂 onAfterBoost：原来这一格写的是 `onAllyBoost`，而这份引擎**从不派发**
     `runEvent("Boost")` / `runEvent("AllyBoost")`（全文件只有 `sim/battle.js:1653`
     `runEvent("AfterBoost", target, source, effect, boost)` 这一处）⇒ 旧处理器一次都没跑过，
     不报错、只是永远不触发，委屈/加油给的那几层只是个空计数。
     ⚠ 同时换掉了"给谁加"：旧实现是往 target 身上再塞 +1 段（用的还是 `boostBy` —— 那条**不发机器行**，
     段位条和战斗文字都不会动，见铁律 #22/#7），按词条字面它说的"额外获得1层"是**这枚印记自己 +1 层**。
     补层走引擎自己的 restart 通道：封顶（99）和"一条 -sidestart 带总层数"那本账都在
     `onSideRestart` 里，这里抄第二份迟早会漂。 */
  onAfterBoost(boost, target, source, effect) {
    if (!boost || !target || !target.hp) return;
    /* 只数己方受益：对面被威吓之类压下去不算（effectState.target 就是这枚印记挂着的那一侧）。 */
    if (target.side !== this.effectState.target) return;
    if (!Object.keys(boost).some((k) => boost[k] > 0)) return;
    /* source 不能传 null：side.js:213 那一段要拿 source.getSlot() 记来源格子，null 会直接抛。 */
    target.side.addSideCondition(this.effect.id, target, { id: this.effect.id, rocoMarkStacks: 1 });
  },
}
