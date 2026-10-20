{
  name: "Huadie",
  num: -20260921,
  rating: 4,
  desc: "化茧 (Roco Kingdom): when a move would knock this Pokemon out, it gains 1 stack of Menghua and takes no damage from that hit. Each stack reverts it one evolution stage at the end of the turn, its stats dropping with it. Triggers at most twice per battle, and never if this Pokemon has no previous evolution.",
  shortDesc: "Nullifies a lethal hit and reverts one evolution stage (Menghua stack in the Roco system). Max 2 per battle.",
  rocoBattleSide: "roco",  /* 它摸的是萌化那一格（在册印记之一）的账 ⇒ 归洛克那一栏；关着时那一格不推、只走免死与退阶 */
  rocoNativeDesc: true,    /* 甲方 2026-10-11 ③「切换系统后介绍也会变」⇒ 关着时屏上换 native 那一句 */

  flags: {
    failroleplay: 1,
    noreceiver: 1,
    noentrain: 1,
    notrace: 1,
    failskillswap: 1,
    cantsuppress: 1,
    breakable: 1,
  },

  /* Ability data is deepFreeze'd by the dex, but its functions stay callable, so the helpers */
  /* live here instead of being duplicated in every handler. Called as this.effect.huadieX(this, ...). */

  huadiePrevo(battle, pokemon) {
    /* COBBLED: Cobblemon sends species payloads with a `preevo` key, never Showdown's own */
    /* `prevo`, so species.prevo alone is always "" for anything Cobblemon registered. */
    const id = (pokemon.species.preevo || pokemon.species.prevo || "").split(":").pop();
    if (!id) return null;
    const prevo = battle.dex.species.get(id);
    return prevo.exists ? prevo : null;
  },

  /* COBBLED: Pokemon#setSpecies() refreshes storedStats but leaves maxhp alone for a Pokemon */
  /* that already has one, so the "种族资质相应降低" half of Menghua has to be recomputed here. */
  huadieReshape(battle, pokemon) {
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

  /* Walks the chain back up to `stages` steps, one forme change at a time. Used both at the end of */
  /* the trigger turn and on every later switch-in, because clearVolatile() resets the species. */
  huadieRevert(battle, pokemon, stages) {
    let reverted = 0;
    while (reverted < stages) {
      const prevo = this.huadiePrevo(battle, pokemon);
      if (!prevo) break;
      pokemon.formeChange(prevo.name, battle.effect, false);
      this.huadieReshape(battle, pokemon);
      reverted++;
    }
    return reverted;
  },

  huadieMenghua(battle, pokemon, stacks) {
    /* 萌化只做槽位上的可见标记（见 conditions/menghua.js），绝不碰 Pokemon#status：那个槽只有一个，
       占住了中毒/灼伤/麻痹就全都上不去了。 */
    const side = pokemon.side;
    if (!side.sideConditions.menghua) {
      side.addSideCondition("menghua", pokemon, battle.effect);
      return;
    }
    /* 已有标记时补发一条 -sidestart 报新层数：层数写在行尾，Java 的 ShowdownLogParser 读第 4 段
       直接赋值。旧写法是"再发一条不带数的、让 Java 数出现次数" —— 而每条 -sidestart 在 Cobblemon
       那边固定停 2 秒（SideStartInstruction → dispatchWaiting(2.0f)），一次只发一条。 */
    side.sideConditions.menghua.stacks = stacks;
    battle.add("-sidestart", side, battle.dex.conditions.get("menghua").name, stacks);
  },

  onDamagePriority: -100,

  /* 判定只问那一座桥（0.4.120 唯一出处；桥断=默认开着，与那座桥同侧）。数据对象自挂的辅助
     函数在事件代理上没有镜像（铁律 #33）⇒ 一律从 this.effect.rocoOn(…) 那一侧调。 */
  rocoOn(pokemon) {
    const battle = pokemon && pokemon.battle;
    if (!battle) return true;
    const gateNow = battle.dex.conditions.get("rocoenergy");
    return !gateNow || !gateNow.exists || typeof gateNow.rocoOn !== "function" || gateNow.rocoOn() !== false;
  },

  onDamage(damage, target, source, effect) {
    if (!effect || effect.effectType !== "Move") return;
    if (damage < target.hp) return;
    if ((target.abilityState.huadieStacks || 0) >= 2) return;
    if (!this.effect.huadiePrevo(this, target)) return;

    /* 两种闸位共用同一本账（额度 `huadieStacks` + 回合末那一笔 `huadiePending`）：甲方 2026-10-16
       「把化蝶的特性在cobblmon系统中触发后退化加上」⇒ 关着那一侧从"只免死"翻成"免死 + 退一阶"，
       于是**退形态那一半两边都要走**，旧那本第二账 `huadieNative` 整条删掉（铁律 #38：同一件事两本账必漂）。
       分岔只剩"要不要往阵营上推萌化那一格"，那一问在 `onUpdate` 里（见那里）。 */
    target.abilityState.huadieStacks = (target.abilityState.huadieStacks || 0) + 1;
    target.abilityState.huadiePending = (target.abilityState.huadiePending || 0) + 1;
    this.add("-activate", target, "ability: Huadie");
    /* 免疫此次伤害. 0 keeps the hit "land" but subtracts nothing, which is what the */
    /* rest of the damage step expects; the -damage line that follows shows no HP change. */
    return 0;
  },

  onSwitchIn(pokemon) {
    const stacks = pokemon.abilityState.huadieStacks;
    if (!stacks) return;
    /* COBBLED: Pokemon#clearVolatile() — which every switch-out runs — ends with */
    /* setSpecies(this.baseSpecies), so the de-evolved species is wiped on the bench while the */
    /* recomputed maxhp survives. 萌化 "下场不会消失", so revert again from the stack count. */
    /* 萌化 的槽位标记与层数都不在 volatiles 里，所以这里不需要重新播报任何东西。 */
    if (pokemon.species.name === pokemon.baseSpecies.name) {
      this.effect.huadieRevert(this, pokemon, stacks);
    }
  },

  onUpdate(pokemon) {
    let pending = pokemon.abilityState.huadiePending;
    if (!pending) return;
    pokemon.abilityState.huadiePending = 0;
    if (!pokemon.hp || pokemon.transformed) return;

    this.effect.huadieRevert(this, pokemon, pending);
    /* 萌化那一格只在开着玩法时推：它是洛克那一族的阵营印记（§8 #196 那条红线一条没退），
       而 `huadieMenghua` 在"已有标记"那一支是**直接写** `sideConditions` 的（不走 `onSideStart`，
       所以萌化自己那句"闸=关就不落"罩不到这一路）⇒ 必须在这儿问那一座桥。 */
    if (this.effect.rocoOn(pokemon)) {
      this.effect.huadieMenghua(this, pokemon, pokemon.abilityState.huadieStacks || 1);
    }
  },
}
