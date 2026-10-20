{
  name: "Menghua",
  /* 萌化是化茧的可见标记，挂在槽位上，而且刻意不占异常状态槽。 */
  /* 原因：Pokemon#status 全游戏只有一个槽，trySetStatus 在槽被占时直接返回 false —— 萌化一旦 */
  /* 做成状态，中毒/灼伤/麻痹/睡眠/冰冻在它期间一个都上不去，这与「萌化了照样能吃负面效果」相反。 */
  /* 它标 neutral 而不是不标：所有互斥比较都只认 "positive"/"negative"，所以它不参与印记的 */
  /* 1正1负 互斥（印记不该把萌化挤掉，反之也一样），但 Java 侧的名册靠这个字段认「要上屏的印记」—— */
  /* 0.4.66 起名册不再自带表，改成现扫条件脚本，萌化不标就画不出来了。 */
  markPolarity: "neutral",
  markKind: "debuff",     /* 词条 1013：减益不参与 3010 的 1正1负，各自独立可共存 */
  /* 真正的层数与退化由 Pokemon#abilityState.huadieStacks 决定，见 abilities/huadie.js。 */
  effectType: "SideCondition",

  /* 招式「退化」也要给对手叠萌化并真的退化，所以把预进化/体型重算放在这里共用。 */
  /* huadie.js 里那份是给特性触发用的，两边各留一份，避免把特性改坏。 */
  huadiePrevo(battle, pokemon) {
    /* COBBLED: Cobblemon sends species payloads with a `preevo` key, never Showdown's own */
    /* `prevo`, so species.prevo alone is always "" for anything Cobblemon registered. */
    const id = (pokemon.species.preevo || pokemon.species.prevo || "").split(":").pop();
    if (!id) return null;
    const prevo = battle.dex.species.get(id);
    return prevo.exists ? prevo : null;
  },

  huadieReshape(battle, pokemon) {
    /* COBBLED: Pokemon#setSpecies() refreshes storedStats but leaves maxhp alone for a Pokemon */
    /* that already has one, so the "种族资质相应降低" half of Menghua has to be recomputed here. */
    const hpBefore = pokemon.hp;
    pokemon.baseMaxhp = Math.floor(
      Math.floor(
        2 * pokemon.species.baseStats["hp"] +
          pokemon.set.ivs["hp"] +
          Math.floor(pokemon.set.evs["hp"] / 4) +
          100
      ) *
        pokemon.level /
        100 +
        10
    );
    const maxhp = pokemon.volatiles["dynamax"] ? 2 * pokemon.baseMaxhp : pokemon.baseMaxhp;
    pokemon.maxhp = maxhp;
    if (pokemon.hp > maxhp) {
      pokemon.sethp(maxhp);
      battle.add("-damage", pokemon, pokemon.getHealth);
    }
    return hpBefore;
  },

  /* 给 pokemon 加一层萌化并立刻退化一阶。true=成功，false=没得退。 */
  huadieApply(battle, pokemon) {
    const cond = battle.dex.conditions.get("menghua");
    const prevo = this.huadiePrevo(battle, pokemon);
    if (!prevo) return false;
    pokemon.abilityState.huadieStacks = (pokemon.abilityState.huadieStacks || 0) + 1;
    pokemon.formeChange(prevo.name, battle.effect || cond, false);
    this.huadieReshape(battle, pokemon);
    const side = pokemon.side;
    if (!side.sideConditions.menghua) {
      side.addSideCondition("menghua", pokemon, battle.effect || cond);
    } else {
      /* 已有标记时补发一条 -sidestart 报新层数。层数写在行尾（Java 的 ShowdownLogParser 读第 4 段
         直接赋值），旧写法是"再发一条不带数的、让 Java 数条数" —— 而每条 -sidestart 在 Cobblemon
         那边固定停 2 秒（SideStartInstruction → dispatchWaiting(2.0f)），所以一次只发一条。 */
      const data = side.sideConditions.menghua;
      data.stacks = (data.stacks || 1) + 1;
      battle.add("-sidestart", side, battle.dex.conditions.get("menghua").name, data.stacks);
    }
    return true;
  },

  /* 一次给几层、给完是多少层：萌化没有"招式一次给 N 层"那种口径（层数由特性那边一层一层推），
     但行尾照样要带总数，Java 侧那一格才数得对。 */
  markStackTotal(sourceEffect, current, side) {
    let cap = this.markMaxStacks || 99;
    /* 无忧无虑（skill_000094，宿主菊花梨）：「可获得的萌化层数不受限制。」
       缝做成"特性自己挂一个标记、萌化来问"，和「能量问特性」rocoModifyMoveCost 同一形状 ——
       以后任何作者给自家特性加 `menghuaUnbounded: 1` 就够了，不用回来改萌化。
       ⚠ 这里必须从 side.battle 拿 dex：markStackTotal 是 `this.effect.markStackTotal(...)` 调的，
         那个 `this` 是**数据对象**，上面没有 dex（铁律 #33 同源的那条）。 */
    /* ⚠ `side.active` 在这份引擎里是**数组**（singles 就是第 0 个），不是那只宠 ——
       按对象读 `side.active.ability` 会永远 undefined，判据还全绿（假绿）。 */
    const holder = side && side.active && side.active[0] && side.active[0].ability;
    if (holder) {
      const ab = side.battle.dex.abilities.get(holder);
      if (ab && ab.exists && ab.menghuaUnbounded) cap = Infinity;
    }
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
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, 0, side);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
