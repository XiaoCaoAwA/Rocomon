{
  name: "Paralyze Mark",
  /* 麻痹印记（skill_000588 的「敌方先手-1」+ 甲方 2026-09-30 口径「下回合先手-1，持续一个回合，无法叠加」）。
     词条 1020 把「先手」讲得很死：先手度更高的技能**忽略双方速度差异** —— 所以这条只能走 priority，
     不能像宝可梦原版麻痹那样改成速度减半（那会连伤害公式一起改，语义就错了）。
     不碰 Pokemon#status：甲方定的是"做成印记行的一层，不占异常状态槽"。 */
  markPolarity: "negative",
  markKind: "debuff",     /* 词条 1013：减益不参与 3010 的 1正1负，各自独立可共存 */
  /* 无法叠加：上限 1 层。 */
  markMaxStacks: 1,
  markPriorityPenalty: 1,

  /* 电系免疫（甲方 2026-10-03 第 6 条）：电系精灵免疫麻痹，**原生电系和洛克电系都算**。
     ⚠ 为什么这里用的是一个新牌子 `markImmuneTypes`（复数、数组），而不是家族现成那栏 `markImmuneType`：
     Java 那条正则从产物里读回来是
       RocoScripts IMMUNE = ^\s*markImmuneType:\s*"([a-z_]+)"
     字符集里没有逗号也没有引号外的任何东西 ⇒ 把值写成 "rocoelectric,electric" 不是报错，
     是**匹配不上、Java 干脆不登记这枚的免疫**（铁律 #32 那一族静默失败，0.4.90 的 markArt 就是这个形状）。
     复数那一支带 `s` 在冒号前面，所以那条正则一个字都捞不到 = 故意让它走不到 Java 那侧。
     ⚠ 代价说清：麻痹的结算豁免现在完整生效，但**显示侧**（Java `MarkCatalog.immuneOnField` 那条通道）
     不认这一枚。麻痹本来没有显示通道（那条通道只服务冻结冰壳），所以这一格实际无损；
     将来 Java 抬成"一栏认多系"时，把这两项并回 `markImmuneType` 就行（甲方的"排队"口径）。 */
  markImmuneTypes: ["rocoelectric", "electric"],

  isImmunePokemon(pokemon) {
    /* 系别按 id 化比较（引擎的 toID 口径）：species 里可能是 "rocoelectric"，Kotlin 侧传过来的
       形态大小写不保证（原生那支是 "Electric"），只有 id 化以后两种形状才落在同一条上。 */
    const wants = this.markImmuneTypes || [];
    return pokemon.getTypes().some((t) => wants.indexOf(String(t).toLowerCase().replace(/[^a-z0-9]/g, "")) >= 0);
  },

  isMarkImmune(side) {
    return side.active.filter(Boolean).some((pokemon) => this.isImmunePokemon(pokemon));
  },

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
    /* 电系那侧直接不落印（词条口径「免疫此效果」= 这枚根本不落地，不是落了再豁免）。
       返回 false 之后 side.js:213 那一支会把刚建好的槽位删掉，也就不发 -sidestart ——
       一条印记行在 Cobblemon 那边固定停 2 秒（铁律 #22），免疫还发行之类是白扣玩家两秒。 */
    /* 闸=关 ⇒ 一枚洛克的印记/减益都不许落地（甲方 2026-10-05 那句「关=全部还原」里
       唯一没跟闸的那一格：改道与胶囊跟着闸了，落印没跟）。判定只问那一座桥
       （0.4.120 那座，唯一出处），桥断=默认开着，与那座桥自己那条 `!== false` 同一侧；
       这里不留第二份口径（铁律 #38）。返回 false ⇒ 引擎自己把这一格摘掉
       （sim/side.js:238 singleEvent("SideStart") 假 ⇒ delete + 不发播报）。 */
    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (gateNow && gateNow.exists && typeof gateNow.rocoOn === "function"
        && gateNow.rocoOn() === false) return false;
    if (this.effect.isMarkImmune(side)) return false;
    /* 词条 1013/3010：互斥只管印记那一类。减益（灼烧/中毒/冻结/引电/萌化/麻痹/睡眠）
       既不被踢掉，也不占印记的极性槽。 */
    if (this.effect.markKind === "mark") {
      for (const id in side.sideConditions) {
        const other = this.dex.conditions.getByID(id);
        if (other.id !== this.effect.id && other.markKind === "mark"
            && other.markPolarity === this.effect.markPolarity) side.removeSideCondition(other.id);
      }
    }
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, 0);
    /* armed=0 是"这一回合还不生效"：施加发生在回合内，被施加的那只这回合可能还没动，
       直接改先手就会把「下回合」读成「本回合」。回合末的结算把它拨成 1，生效一整回合。 */
    this.effectState.armed = 0;
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
  },

  onSideRestart(side, source, sourceEffect) {
    /* 换人回来落在电系那只身上时同样不该生效（搬运底座放回也走这一格）。 */
    /* 闸=关 ⇒ 一枚洛克的印记/减益都不许落地（甲方 2026-10-05 那句「关=全部还原」里
       唯一没跟闸的那一格：改道与胶囊跟着闸了，落印没跟）。判定只问那一座桥
       （0.4.120 那座，唯一出处），桥断=默认开着，与那座桥自己那条 `!== false` 同一侧；
       这里不留第二份口径（铁律 #38）。返回 false ⇒ 引擎自己把这一格摘掉
       （sim/side.js:238 singleEvent("SideStart") 假 ⇒ delete + 不发播报）。 */
    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (gateNow && gateNow.exists && typeof gateNow.rocoOn === "function"
        && gateNow.rocoOn() === false) return false;
    if (this.effect.isMarkImmune(side)) return false;
    /* 已经有一层了：不叠层，只把"下回合生效"重新排一次（甲方口径里的持续一个回合）。 */
    this.effectState.armed = 0;
    return false;
  },

  onModifyPriority(priority, pokemon, target, move) {
    if (!this.effectState.armed) return;
    /* 印已经在槽上了（是早先落给非电系那刻留下的），这一回合出手的是电系那只 ⇒ 不压它的先手。
       中毒/冻结那两枚也是同一形状：免疫是**结算时豁免**，不是把别人的层数抹了。 */
    if (pokemon && this.effect.isImmunePokemon(pokemon)) return;
    return priority - (this.effect.markPriorityPenalty || 1);
  },

  onSideResidualOrder: 26,
  /* 记账放在印记行的最后：它只决定"这条印记还在不在"，不该插到其他印记的结算中间。 */
  onSideResidualSubOrder: 20,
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
