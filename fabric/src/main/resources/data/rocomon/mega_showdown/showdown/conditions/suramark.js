{
  name: "Sura Mark",
  /* 暗涌印记：场上的精灵离场后，更换入场的精灵获得随机5层属性减益。 */
  /* 百科口径：印记挂在槽位上，下场不消失、由换上场的精灵继承；一个槽位最多 1 正 + 1 负。 */
  markPolarity: "negative",
  markKind: "mark",         /* 词条 3010：这一类才守「最多 1 正 + 1 负」 */
  /* 结算长在 onSwitchIn（换入场那只吃 5 层减益）⇒ 跟槽不跟宠（甲方 2026-10-02 选的双轨）。 */
  markSlotBound: true,
  /* 贴图名和条件 id 差一个 e（百科原图就叫 suracemark）——0.4.66 起名册由脚本自带， */
  /* Java 不再硬记这条特例。 */
  markArt: "suracemark",
  markMaxStacks: 99,
  markWikiId: "830138",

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

  onSwitchInPriority: 1,
  onSwitchIn(target) {
    if (!target || !target.hp) return;
    /* 词条 3020「随机5层属性减益」+ 3018「属性减益=降低物攻/魔攻/物防/魔防/速度」：
       每层 5 点，随机落在这五项上（同一项可以吃到多点）。层数不参与的话叠层就没意义了。 */
    const stacks = this.effectState.stacks || 1;
    const stats = ["atk", "def", "spa", "spd", "spe"];
    const boosts = {};
    for (let i = 0; i < 5 * stacks; i++) {
      const s = stats[Math.floor(this.random(stats.length))];
      boosts[s] = (boosts[s] || 0) - 1;
    }
    /* 只在五项里分，绝不把命中/闪避卷进来 —— 那两格在洛克模式里仍走引擎原生 ±6 */
    /* 必须走 Battle#boost（sim/battle.js:1584），不能用 target.boostBy：后者是 sim/pokemon.js:858
       的底层改写，只动 boosts 字段、**一条机器行都不发**。而屏上那行段位只认机器行 ——
       服务端 StageSync.java:37-38 解析的就是 |-boost|/|-unboost|，别的来源一个字都不看。
       真机 2026-10-02 甲方那句「没降低换上场的，印记却还在」量的就是这一格：引擎里 atk-2/def-1/spe-2
       已经生效（探针复现得到），屏上段位行和「防御降低了！」的战斗文字却全空。
       发这几行不吃停顿：cb.jar 的 BoostInstruction 里 dispatchWaiting 0 处
       （对照组 SideStartInstruction 是 fconst_2 → dispatchWaiting，一条 2 秒 = 铁律 #22）。 */
    this.boost(boosts, target, null, this.effect);
  },
}
