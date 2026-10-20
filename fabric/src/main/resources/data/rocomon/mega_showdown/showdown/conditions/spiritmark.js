{
  name: "Spirit Mark",
  /* 降灵印记：场上的精灵离场后，更换入场的精灵失去1能量。 */
  /* 百科口径：印记挂在槽位上，下场不消失、由换上场的精灵继承；一个槽位最多 1 正 + 1 负。 */
  markPolarity: "negative",
  markKind: "mark",         /* 词条 3010：这一类才守「最多 1 正 + 1 负」 */
  /* 结算长在 onSwitchIn（换入场那一刻扣 1 能量）⇒ 跟槽不跟宠（甲方 2026-10-02 选的双轨）。
     标了这枚的印记不进 rocomarkfollow 的袋子，主人下场时它留在槽位上照旧打到新来的那只。 */
  markSlotBound: true,
  markMaxStacks: 10,   /* 能量类封顶 10 层（用户 2026-09-30 定）；按层扣血的那几枚仍走 99 */
  markWikiId: "830016",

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
    const stacks = this.effectState.stacks || 1;
    const battle = target.battle || this.battle;
    const cond = battle.dex.conditions.get("rocoenergy");
    if (!cond.exists || !cond.addEnergy) return;
    cond.installBothSides(battle, target);
    /* 每层扣 1 点：和另外几枚负面印记同一个"按层数线性放大"的口径 */
    cond.addEnergy(battle, target, -stacks);
  },
}
