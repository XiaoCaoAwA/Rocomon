{
  name: "Indict Mark",
  /* 引电（词条 3022）：「获得2层引电时，立即受到25%生命的电系伤害，并失去2层引电。（电系精灵免疫此效果）」
     和中毒/灼烧那一族的关键差别：**它不是回合末掉血，而是攒满就放**，所以层数永远只在 0/1 之间走，
     到 2 立刻清空成 0 —— 它是雷鸣天气（词条 3021）每回合递进来的那个计数器。
     来源：雷鸣天气每回合结束 +1 层（rocostorm.js）。 */
  markPolarity: "negative",
  markKind: "debuff",     /* 词条 1013：减益不参与 3010 的 1正1负，各自独立可共存 */
  markMaxStacks: 99,
  markWikiId: "830143",
  markTriggerAt: 2,
  markPercent: 25,
  markImmuneType: "rocoelectric",

  /* 免疫看的是在场那一只的系别，不是槽位（和 burnmark 同一条口径）。 */
  isImmunePokemon(pokemon) {
    const want = this.markImmuneType;
    if (!want) return false;
    /* 甲方 2026-10-03 定：原生电系也免疫引电（rocoelectric ↔ electric 两个都认）。 */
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
    /* 「获得2层引电时，立即…」—— 触发点在拿到第二层的那一下，不是回合末。
       .call(this) 是必需的：handler 里的 this 是引擎那个「战斗 + 当前效果」的代理对象，
       直接 this.discharge() 拿不到（代理上只有战斗的方法），而 discharge 里要用 this.damage /
       this.effectState。和 attackmark 的 markMultiplier.call(this) 同一个写法。 */
    if (this.effectState.stacks >= this.effect.markTriggerAt) this.effect.discharge.call(this, side);
    return true;
  },

  discharge(side) {
    const at = this.effect.markTriggerAt;
    for (const pokemon of side.active) {
      if (!pokemon || !pokemon.hp) continue;
      /* 夹 1 的理由同 thornmark：25% 在正常上限上不会归零，但同一批结算里不许有第二种口径。 */
      this.damage(Math.max(1, Math.floor(pokemon.maxhp * this.effect.markPercent / 100)), pokemon, pokemon, this.effect);
    }
    const left = Math.max(0, (this.effectState.stacks || 0) - at);
    if (!left) {
      /* 放完就整条摘掉，不留一个 0 层的空槽：客户端的层数是数 -sidestart 条数得来的，
         空槽它看不见，引擎侧却还占着印记槽（同极互斥会挡掉别的负面印记），两边迟早对不上。
         removeSideCondition 会走 onSideEnd 补那条 -sideend。 */
      side.removeSideCondition(this.effect.id);
      return false;
    }
    this.effectState.stacks = left;
    /* 层数变了要让 Java 知道，新协议一条就够：行尾带新的总层数，它直接赋值。
       旧写法按剩余层数重播 N 条，而每条 -sidestart 在 Cobblemon 那边固定停 2 秒。 */
    this.add("-sidestart", side, this.effect.name, left);
    return true;
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
