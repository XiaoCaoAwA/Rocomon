{
  name: "Toxic Mark",
  /* 中毒印记（词条 1014，图标百科 830029 那枚六边形）：印记效果，回合结束造成 3% 生命的毒系伤害。
     为什么单独一枚：百科有两条一模一样的伤害文案 ——
       · 1001 中毒   =「回合结束时，造成3%生命的毒系伤害。（毒系精灵免疫此效果）」→ poisonmark（减益）
       · 1014 中毒印记 =「印记效果，回合结束造成3%生命的毒系伤害。」               → 这一枚（印记）
     词条 1036「中毒效果」原文就是「包括中毒和中毒印记」—— 官方自己把它们当两种东西。
     差别不止名字：1014 那一条**没有**毒系免疫那句，也**不受**洗礼（驱散减益）影响，
     而能被倾泻 / 焚烧烙印那类「驱散印记」摘掉。甲方 2026-10-03 定：拆。 */
  /* 挂在槽位上：下场不消失、由换上场的精灵继承（词条 3010），跟个体搬运由 rocomarkfollow 负责。 */
  markPolarity: "negative",
  markKind: "mark",         /* 词条 3010：这一类才守「最多 1 正 + 1 负」 */
  markMaxStacks: 99,
  markWikiId: "830029",

  /* 一次给几层、给完是多少层：层数写在招式上（rocoMarkStacks），印记自己一次算完。
     为什么必须一次算完 —— Cobblemon 每收到一条 -sidestart 就让战斗停 2 秒
     （SideStartInstruction → dispatchWaiting(2.0f)），旧写法一层一行会按层数把停顿叠上去。
     总层数写在行尾交给 Java（ShowdownLogParser 读那条机器行的第 4 段赋值）。 */
  markStackTotal(sourceEffect, current) {
    const cap = this.markMaxStacks || 99;
    const want = (sourceEffect && sourceEffect.rocoMarkStacks) || 1;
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
      /* 词条 1013/3010：互斥只管印记那一类。减益（灼烧/中毒/冻结/引电/萌化/麻痹/睡眠）
      既不被踢掉，也不占印记的极性槽。 */
      if (this.effect.markKind === "mark") {
      for (const id in side.sideConditions) {
      const other = this.dex.conditions.getByID(id);
      if (other.id !== this.effect.id && other.markKind === "mark"
      && other.markPolarity === this.effect.markPolarity) side.removeSideCondition(other.id);
      }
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

  onSideResidualOrder: 26,
  /* 6 光合 / 7 中毒 / 8 灼烧 / 9 冻结 / 10 棘刺（已撤） / 20 麻痹 / 21 睡眠 都被占了，
     这一枚取 11 —— 同 order 里靠 subOrder 定回合末结算的先后，撞号会让两枚的伤害顺序变成未定义。 */
  onSideResidualSubOrder: 11,
  onSideResidual(side) {
    /* 一层 3%、两层 6%…… 按层数线性放大，这是它和宝可梦原版中毒（固定 1/8）的关键差别。
       基数用 maxhp 而不是 baseMaxhp：萌化退化后卡片上限会掉，扣血要跟着当前上限走。 */
    const stacks = this.effectState.stacks || 1;
    for (const pokemon of side.active) {
      if (!pokemon || !pokemon.hp) continue;
      /* 夹 1 的理由同 thornmark（低上限宠 floor 成 0 会「播伤害不掉血」），不是新规则。 */
      this.damage(Math.max(1, Math.floor(pokemon.maxhp * 3 * stacks / 100)), pokemon, pokemon, this.effect);
    }
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
