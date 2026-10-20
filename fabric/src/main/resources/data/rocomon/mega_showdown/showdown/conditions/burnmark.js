{
  name: "Burn Mark",
  /* 灼烧印记（词条 1002）：「回合结束时，造成2%生命的火系伤害，并衰减一半层数。（火系精灵免疫此效果）」
     和中毒印记的关键差别是**它自己会衰减** —— 中毒的层数只涨不跌，灼烧每结算一次掉一半。 */
  markPolarity: "negative",
  markKind: "debuff",     /* 词条 1013：减益不参与 3010 的 1正1负，各自独立可共存 */
  markMaxStacks: 99,
  markTakeoverStacks: 1,
  markWikiId: "830071",
  markPercent: 2,
  markImmuneType: "rocofire",

  /* 免疫看的是在场那一只的系别，不是槽位：免疫时既不扣血也不衰减，层数留在槽上等下一只非火系。
     系别按 id 化比较（引擎 toID 的口径），species 里写的是 "rocofire"，Kotlin 传过来的大小写不保证。 */
  isImmunePokemon(pokemon) {
    const want = this.markImmuneType;
    if (!want) return false;
    /* 甲方 2026-10-03 定：原生火系也免疫灼烧（rocofire 剥掉 roco 前缀 = fire，两个都认）。
       只认 markImmuneType 这一格，不另开第二份名单（铁律 #38）。 */
    const twin = want.indexOf("roco") === 0 ? want.slice(4) : want;
    return pokemon.getTypes().some((t) => {
      const id = String(t).toLowerCase().replace(/[^a-z0-9]/g, "");
      return id === want || id === twin;
    });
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
    if (this.effect.isMarkImmune(side)) return false;
    if (this.effectState.stacks >= this.effect.markMaxStacks) return false;
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, this.effectState.stacks);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
    return true;
  },

  onSideResidualOrder: 26,
  onSideResidualSubOrder: 8,
  onSideResidual(side) {
    /* 「（火系精灵免疫此效果）」免疫的是**整个结算**，不只是那笔伤害 —— 层数也不衰减。
       否则一只火系站在场上空转几回合，印记会被自己衰减磨没，那就不叫免疫了。 */
    if (this.effect.isMarkImmune(side)) return;
    const stacks = this.effectState.stacks || 1;
    const percent = this.effect.markPercent;
    for (const pokemon of side.active) {
      if (!pokemon || !pokemon.hp) continue;
      /* 夹 1 的理由同 thornmark：一层 2% 打在 12 血宠上是 floor(0.24)=0，播报照发、血不掉。 */
      this.damage(Math.max(1, Math.floor(pokemon.maxhp * percent * stacks / 100)), pokemon, pokemon, this.effect);
    }
    /* 词条 1002 那句「并衰减一半层数」照留（向下取整），但 **1 层是底**：
       甲方 2026-10-03「灼烧中毒冰冻负面效果是一直持续到战斗结束」⇒ 旧那支「归零就整条摘掉」已废
       （真机读数就是它：0.4.97 那一局 `层数=` 依次 10 / 5 / 2 / 1，再一回合 chip 整个没了）。
       1 层时 left === stacks ⇒ 直接 return，一个字节都不发（铁律 #22：一条 -sidestart = Cobblemon
       固定停 2 秒，层数没变还发行就是每回合白等 2 秒）。 */
    const left = Math.max(1, Math.floor(stacks / 2));
    if (left === stacks) return;
    this.effectState.stacks = left;
    /* 引擎里偷偷改 effectState.stacks，Java 那侧看不见 —— 它读的是机器行。
       新协议一条就够：-sidestart 行尾带上衰减后的总层数，ShowdownLogParser 直接赋值。
       旧写法是「一条 -sideend 清零 + left 条 -sidestart 重建」，而每条 -sidestart 在 Cobblemon
       那边固定停 2 秒 —— 10 层灼烧每回合末要白等 10 秒。条件没离开槽位，所以不播 -sideend。 */
    this.add("-sidestart", side, this.effect.name, left);
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
