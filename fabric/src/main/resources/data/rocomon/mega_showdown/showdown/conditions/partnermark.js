{
  name: "Partner Mark",
  /* 伙伴印记（最好的伙伴 skill_000101 触发后的正印记）：攻/防/速各 +20%。
     洛克的「攻防速」是物攻/物防/速度，不含魔攻魔防，所以只挂这三个 onModify*。 */
  markPolarity: "positive",
  markKind: "mark",         /* 词条 3010：这一类才守「最多 1 正 + 1 负」 */
  /* 百科文案给的是定值 +20%，Terms 里查不到这条印记词条（搜「攻防速」「伙伴」0 命中），
     所以按不叠层做：再触发只由特性回 2 能量，层数与倍率都不涨。 */
  markMaxStacks: 1,
  /* 注意：这串是**特性**的 game_id，不是 Terms 词条 id（这条印记在 Terms 里没有词条）。 */
  markWikiId: "200191",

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

  /* 没有 onSideRestart：SideRestart 找不到处理器就返回 false，
     所以「再 add 一次」既不加层也不重复播文字（能量由特性那边给）。 */

  onModifyAtk(atk) {
    return this.chainModify(1.2);
  },

  onModifyDef(def) {
    return this.chainModify(1.2);
  },

  onModifySpe(spe) {
    return this.chainModify(1.2);
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
