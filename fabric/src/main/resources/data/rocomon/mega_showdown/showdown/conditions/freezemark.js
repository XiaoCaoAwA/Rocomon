{
  name: "Freeze Mark",
  /* 冻结印记（词条 1004）：「冻结5%生命，若当前生命低于冻结比例，则力竭。（冰系精灵免疫此效果）」
     一层冻 5%。它不扣血，只在回合末做一次"血够不够"的判决 —— 所以血条上那段冰层是**安全线**，
     不是已受到的伤害，客户端要单独画（甲方 2026-09-30 特别点了这条动画）。 */
  markPolarity: "negative",
  markKind: "debuff",     /* 词条 1013：减益不参与 3010 的 1正1负，各自独立可共存 */
  markMaxStacks: 20,
  markTakeoverStacks: 1,
  markWikiId: "830076",
  markFreezePercent: 5,
  /* 20 层 x 5% = 100%，封顶就是 100%（甲方 2026-10-01：「最高 20 层因为 20 层就百分之百了」）。
     叠满 20 层时判据 hp > floor(上限 x 100/100) 恒假 —— 满血也力竭，这是设计不是漏洞。
     旧口径是封顶 95% 留一线，怕一上印记就判死；那道闸已经按甲方口径撤掉，别加回来。 */
  markFreezeCap: 100,
  markImmuneType: "rocoice",

  isImmunePokemon(pokemon) {
    const want = this.markImmuneType;
    if (!want) return false;
    /* 甲方 2026-10-03 定：原生冰系也免疫冻结（rocoice ↔ ice 两个都认）。
       ⚠ Java 那侧只读单值那格（RocoScripts 的正则没有逗号），冰壳画不画还是按 rocoice 判 ——
       印不落的时候本来就没有冰壳，所以这一格屏上不会打架。 */
    const twin = want.indexOf("roco") === 0 ? want.slice(4) : want;
    return pokemon.getTypes().some((t) => {
      const id = String(t).toLowerCase().replace(/[^a-z0-9]/g, "");
      return id === want || id === twin;
    });
  },

  isMarkImmune(side) {
    return side.active.filter(Boolean).some((pokemon) => this.isImmunePokemon(pokemon));
  },

  /* 层数 → 冻结比例（百分比）。客户端那侧要画同一条线，所以这个算法只有一份口径：
     HUD 的 FreezeBarRenderer.ratio() 就是它的逐字翻版（min(封顶, 每层×层数)），
     两个数不许各写一份 —— 沙盒 AF 组逐条比这三个数。 */
  freezeRatio(stacks) {
    return Math.min(this.markFreezeCap, this.markFreezePercent * (stacks || 0));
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

  /* 「使敌方获得冻结时…」那一族特性的问句（甲方 2026-10-10 落 捉迷藏 skill_000039 时定的形状）。
     形状照 0.4.107「能量问特性」与 0.4.124「萌化问特性」那两条同形先例：**冻结这一侧只留一个问句**，
     谁想在"敌方获得冻结"那一刻记自己的账，就在自己的特性 JS 上写一颗 rocoMarkLanded，
     不用回来改这颗印记（开放编辑那条红线；以后 抓到你了 skill_000219 复用同一句即可）。
     ⚠ 两条铁的：① 处理器代理当第一个参数递进去（数据对象自己挂的方法在代理上没有镜像，铁律 #33）；
        ② battle 从 side 上拿，不许拿形参当 Battle（铁律 #54 那条：handler 的 target 不一定是想要的对象）。
     ⚠ 只在**落地成立**之后才问：调用点在上面那两颗函数的末尾，免疫/闸=关/封顶那三条早退都够不到。 */
  askLanded(handler, side, source, markId) {
    if (!source || !source.ability) return;
    /* 特性 id 在引擎里是**小写归一形**（现读：存储对象上 source.ability = "zhuomichangprobe"），
       所以这里直接把它当键交给 dex.abilities.get 就行，不许自己拼大小写。 */
    const ab = side.battle.dex.abilities.get(source.ability);
    if (ab && ab.exists && typeof ab.rocoMarkLanded === "function") {
      ab.rocoMarkLanded(handler, side, source, markId);
    }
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
    /* 落地了 ⇒ 这才算词条那句「使敌方获得冻结」的一次（第一次挂上走这一颗） */
    this.effect.askLanded(this, side, source, this.effect.id);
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
    /* 槽上本来就有、但这一次**层数真的涨了** ⇒ 同样算「敌方又获得了一次冻结」。
       上面那行 return false（已封顶）走不到这里：封顶之后再打就不算"获得"。
       ⚠ 这条分界是量出来的，不是定的：sim/side.js:222-226 决定重复施加只回调这颗、
       而 _probe/gw_zhuomichang_probe.js M2/M8b 读到 start 恒 1 / restart 跟着涨。 */
    this.effect.askLanded(this, side, source, this.effect.id);
    return true;
  },

  onSideResidualOrder: 26,
  onSideResidualSubOrder: 9,
  onSideResidual(side) {
    /* 冰系在场：整条效果不结算（既不判死也不掉层）。 */
    if (this.effect.isMarkImmune(side)) return;
    const ratio = this.effect.freezeRatio(this.effectState.stacks);
    if (!ratio) return;
    for (const pokemon of side.active) {
      if (!pokemon || !pokemon.hp) continue;
      if (pokemon.hp > Math.floor(pokemon.maxhp * ratio / 100)) continue;
      /* 力竭＝HP 归零、直接下场（甲方 2026-09-30 定的口径）。走 damage() 而不是手写 hp=0：
         那条路会把 -damage 打到 0/上限、再按正常流程排 faint 队列，客户端血条和下场才跟得上。 */
      this.damage(pokemon.hp, pokemon, pokemon, this.effect);
    }
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
