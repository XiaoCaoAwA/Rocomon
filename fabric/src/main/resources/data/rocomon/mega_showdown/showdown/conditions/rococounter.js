{
  name: "Roco Counter",
  /* 应对（词条 1015/1016/1017）的判定底座：三档共用同一套骨架 ——
       若敌方本次使用的是 X 类技能，则本技能应对成功，本次行动必定先手，且触发应对效果。
     判定发生在**双方都还没出手之前**，所以不能借 Showdown 的 protect 家族（那是无条件挡一次）。

     和 rocoenergy / rococritzero / rocoweather 同一套「系统底座」口径：不发 -sidestart 文字、
     不进印记名册、不参与极性互斥，玩家看不见它，只有出手顺序和冷却不一样。

     3a 只做闸门：分类、必定先手、防御招冷却、本回合减伤 volatile 的回收。
     带「应对X：…」分支的那 53 条防御招留到 3b 按同一模板铺。 */
  effectType: "SideCondition",

  /* 三档的取值域（招式上的 rocoCounter 只能是这三个之一）。 */
  TIERS: ["status", "attack", "defend"],
  /* 「必定先手」用一条远超原生最大先手度（+5）的常数，而不是去改引擎的排序：
     排序吃 action.priority，原生 +1 的先手招照样被压住。 */
  FIRST_MOVE_BONUS: 1000,

  /* 洛克分类和 Showdown 类别不是一一对应：百科的「防御」在 Showdown 侧也是 Status，
     只靠 category 分不出防御和状态，所以防御那一档由招式自己带 rocoDefend。
     Java 侧那份 roco_defend_moves.json 是同一个理由（分类图标推不出防御）。 */
  classify(move) {
    if (!move || !move.exists) return null;
    if (move.rocoDefend) return "defend";
    return move.category === "Status" ? "status" : "attack";
  },

  /* 对面这回合声明的是哪一招。时刻很关键，一条路不够：
       1) commitDecisions 里 queue.addChoice 是**逐边**跑的 —— 算我方 priority 时，对面的 action
          还躺在 side.choice.actions 里（sim/side.js:550 只有 moveid，没有 move），队列里只有我方自己。
       2) beforeTurn 之后引擎还会按 gen>=8 重算一遍全队 priority（sim/battle.js:2491 那段），
          那时 choice 已经 clearRequest 掉，能读到的只有队列里这两条 move action。
     所以两处都查，只查一处的那一次重算会把应对判成失败，priority 掉回 0，先手就地失效。 */
  declaredMove(battle, pokemon) {
    for (const foe of battle.sides) {
      if (foe === pokemon.side) continue;
      const acts = [...(battle.queue && battle.queue.list ? battle.queue.list : []),
                    ...(foe.choice.actions || [])];
      for (const act of acts) {
        if (!act || act.choice !== "move" || !act.pokemon) continue;
        if (act.pokemon.side !== foe) continue;
        if (!act.pokemon.isActive || !act.pokemon.hp) continue;
        const id = act.moveid || (act.move && (act.move.id || act.move));
        if (!id) continue;
        const mv = battle.dex.moves.get(id);
        if (mv.exists) return mv;
      }
    }
    return null;
  },

  succeeded(battle, pokemon, move) {
    const want = move && move.rocoCounter;
    if (!want) return false;
    const foe = this.declaredMove(battle, pokemon);
    return !!foe && this.classify(foe) === want;
  },

  installBothSides(battle, source) {
    for (const side of battle.sides) {
      if (side && !side.sideConditions.rococounter) side.addSideCondition("rococounter", source);
    }
  },

  onSideStart(side) {
    /* 系统底座：不发 -sidestart */
  },

  /* 词条 1016 那句「使用后，携带的防御技能进入1回合冷却」——成功失败都进（原文只看"使用后"）。
     记在 pokemon.m 上，和能量同一本账。
     注意 handler 里的 this 就是 Battle 本人，没有 this.battle 可拿（天气那两个文件就是被这一下炸出来的），
     所以回合数一律从 pokemon.battle / side.battle 取。 */
  onAfterMove(pokemon, target, move) {
    if (move && move.rocoDefend) pokemon.m.rocoDefendCd = pokemon.battle.turn;
  },

  /* 冷却走引擎的置灰（和能量不足同一条路），客户端不用改就能看见格子灰掉。 */
  onDisableMove(pokemon) {
    const cd = pokemon.m && pokemon.m.rocoDefendCd;
    if (!cd || pokemon.battle.turn > cd + 1) return;
    for (const slot of pokemon.moveSlots) {
      if (!slot || !slot.id) continue;
      if (pokemon.battle.dex.moves.get(slot.id).rocoDefend) {
        pokemon.disableMove(slot.id, false, this.effect);
      }
    }
  },

  /* 减伤只活一回合：回合末（所有行动都结算完）统一摘掉。
     顺序给到 100，排在能量(20)和印记(26)后面，别把本回合该吃的伤害提前放过。 */
  onSideResidualOrder: 100,
  onSideResidual(side) {
    for (const pokemon of side.active) {
      if (pokemon && pokemon.volatiles.rocoshield) pokemon.removeVolatile("rocoshield");
    }
  },
}
