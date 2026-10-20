{
  name: "Attack Mark",
  /* 攻击印记 (positive mark): every move used by the Pokemon standing in this slot gets +10% */
  /* base power per stack. */
  markPolarity: "positive",
  markKind: "mark",         /* 词条 3010：这一类才守「最多 1 正 + 1 负」 */
  /* 层数上限按洛克口径放到 99（用户 2026-09-29：「层数最多叠到99层」）。
     但**效果**仍然只折算到 +6 能力阶级 —— 宝可梦的阶级表就到 +6（×4）为止，
     7 层往上只涨计数、倍率不再涨，那是 markStageCeiling 管的，不是这里。 */
  markMaxStacks: 99,
  markStageCeiling: 6,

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

  /* 效果改成宝可梦的能力阶级：一层 = 攻击/特攻各 +1 阶级，即 ×1.5，两层 ×2.25。 */
  /* 用能力修正而不是真的 boostBy，是因为印记挂在槽位上：真阶级会跟着宝可梦下场而丢失， */
  /* 也没法在印记被驱散时还原；用修正值则天然满足「换上场继承、驱散即恢复」。 */
  /* 层数折算成能力阶级，并且用宝可梦自己的阶级表：+1=×1.5、+2=×2、+3=×2.5 …… +6=×4， */
  /* 到 +6 就顶死（不是 1.5 的几何叠加，那样六层会冲到 ×11.4）。 */
  markStages() {
    return Math.min(this.effectState.stacks || 1, this.effect.markStageCeiling || 6);
  },

  markMultiplier() {
    return (2 + this.effect.markStages.call(this)) / 2;
  },

  onModifyAtk(atk) {
    return this.chainModify(this.effect.markMultiplier.call(this));
  },

  onModifySpA(spa) {
    return this.chainModify(this.effect.markMultiplier.call(this));
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
