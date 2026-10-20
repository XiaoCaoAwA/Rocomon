{
  name: "Poison Mark",
  /* 中毒（词条 1001，**减益**）：回合末扣 3% 最大 HP × 层数，毒系伤害。
     ⚠ 2026-10-03 拆分：这枚原先把 1001 中毒 与 1014 中毒印记 混成一条（文件头那句
     「词条 1014+1001」就是当时的自白）。百科 1036「中毒效果」原文「包括中毒和中毒印记」
     说明官方是两种东西 —— 1014 现在单独住 toxicmark.js（印记类，不带毒系免疫）。 */
  /* 归属：**跟个体不跟槽**（甲方 2026-10-02 定的双轨，词条 1006 萌化那句「下场不会消失」是百科依据）。
     搬运由底座 rocomarkfollow 的 park/restore 负责 —— 主人下场摘进 pokemon.m.rocoMarks、回来原样放回。
     ⚠ 本行 2026-10-03 之前写的是「挂在槽位上…由换上场的精灵继承」，那是词条 3010 的旧结案、已被
     甲方推翻，属于会误导下一个人的死档，别再照它答。 */
  markPolarity: "negative",
  markKind: "debuff",     /* 词条 1013：减益不参与 3010 的 1正1负，各自独立可共存 */
  markMaxStacks: 99,
  /* 免疫走词条 1001 原文那句「（毒系精灵免疫此效果）」—— 它是 1014 中毒印记**没有**的一句。 */
  markWikiId: "830077",
  markTakeoverStacks: 1,
  /* 词条 1001 的「（毒系精灵免疫此效果）」：免疫看的是**在场那只**的系别，不是槽位，
     所以免疫时层数原样留在槽上，换回非毒系还得继续咬。洛克侧的毒系 = rocopoison。 */
  markImmuneType: "rocopoison",

  isImmunePokemon(pokemon) {
    /* 系别按 id 化比较（引擎的 toID 口径）： species 里写的是 "rocopoison"，
       但 Kotlin 侧传过来的形态大小写不保证，只有 id 化以后两种形状都落在这一个串上。 */
    /* 甲方 2026-10-03 定：免疫**包括 cobblemon 那一系和洛克那一系**（原生毒系宠也免疫中毒）。
       roco 系 id 剥掉 `roco` 前缀就是原生那一系（rocopoison ↔ poison），所以还是只认
       markImmuneType 这一格，不写第二份名单 —— 两个字段迟早会漂（铁律 #38 同一条病）。 */
    const want = this.markImmuneType;
    if (!want) return false;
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
  onSideResidualSubOrder: 7,
  onSideResidual(side) {
    /* 洛克百科 1014 原文：「印记效果，回合结束造成3%生命的毒系伤害。」
       一层 3%、两层 6%…… 按层数线性放大，这是它和宝可梦原版中毒（固定 1/8 = 12.5%）的关键差别。
       用户 2026-09-29 定：「负面印记效果按照洛克的来做」，推翻更早那版"改成宝可梦 1/8"。
       基数用 maxhp 而不是 baseMaxhp：萌化退化后卡片上限会掉，扣血要跟着当前上限走。 */
    const stacks = this.effectState.stacks || 1;
    for (const pokemon of side.active) {
      if (!pokemon || !pokemon.hp) continue;
      if (this.effect.isImmunePokemon(pokemon)) continue;
      /* 夹 1 的理由同 thornmark（低上限宠 floor 成 0 会"播伤害不掉血"），不是新规则。 */
      this.damage(Math.max(1, Math.floor(pokemon.maxhp * 3 * stacks / 100)), pokemon, pokemon, this.effect);
    }
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
