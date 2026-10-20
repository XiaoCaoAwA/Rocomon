{
  name: "Roco Mark Follow",
  /* 印记搬运底座（#159，甲方 2026-10-02 定「跟随个体：下场带走、重新上场还在」）。
     这不是印记，是第七枚系统底座 —— 没有 markPolarity，所以 RocoScripts 那条
     「按 markPolarity: 现扫」的通道不会把它登记进名册，Java 侧 MarkCatalog.tracks 也就不会为它打行：
     它自己既不上 chip 行、也不发 -sidestart（铁律 #22：一条 -sidestart = Cobblemon 停 2 秒）。

     双轨口径（甲方在两个候选里选了「双轨：持续型跟宠，进场触发型跟槽」）：
       · 结算长在「换入场」那一刻上的三枚 —— 棘刺(词条 1019)/暗涌(3020)/降灵 —— 数据里标
         markSlotBound: true，**留在槽位**，换上来的那只照旧挨。它们要是也跟了宠，
         就等于永远打不到新来的那只，甲方报的那个 bug 会反过来变成这三枚失效。
       · 其余 18 枚（每回合末掉血 / 改能力段位 / 改优先级 / onHit 结算）跟着那只宠走：
         主人下场时从槽位摘掉、层数存进 pokemon.m.rocoMarks，主人回来时原样放回去。

     四条缝都是量出来的（_probe/mark_owner_probe.js，实测值写在行尾）：
     ① 个体上唯一活得过换人的地方是 pokemon.m（sim/pokemon.js:92 建、全文件只那一处赋值）。
        换下场只是 side.pokemon 里换个下标，对象身份和 m 都保住了（mSurvived=true）。
        不能用名字认人：battle-actions.js:207 发的是 getDetails()，那是 种+uuid+等级 的字符串，
        同名同宠同级别就撞。⇒ 袋子挂在 m 上、身份靠对象引用，不存字符串。
     ② 条件一旦被 side.removeSideCondition 摘掉就再也收不到任何事件（side.js:260 是 delete 表项），
        ⇒ 摘下来之后必须由一个**常驻**底座放回去，底座自己不许被摘。
     ③ 放回时递一个假 sourceEffect {rocoMarkStacks: n}，走各枚印记自己的
        markStackTotal(sourceEffect, 0) = min(封顶, 0+n) ⇒ 层数精确还原（reAddStacks=6），
        21 枚印记的数据一个都不必改。
     ④ 词条 3010 的「一个槽位最多 1 正 + 1 负」是各枚印记 onSideStart 里的同极互斥给的，
        放回也会触发它 —— 所以**同极已经占槽时必须让路**（不搬），否则搬运会把棘刺这类
        跟槽的印记踢掉，把甲方的 bug 修成另一条红线。层数留在袋子里，槽位空了下次换人再补。

     时机：onSwitchInPriority 100 > 那三枚自己的 1（sim/battle.js:265 comparePriority 按
     priority 降序排，:568 那趟 speedSort 用的就是它），所以棘刺结算时读到的槽位已经是
     「搬完」的定局。

     ⚠ 下面几个辅助函数都是拿 `this.effect.park(dex, …)` 调的：那样 `this` 是数据对象本身，
        没有 .dex / .effectState / .damage 那些战斗上下文（rocogain.getDrain 同一条规矩），
        所以要用 dex 的地方一律从参数递进来。 */
  effectType: "SideCondition",

  /* 装法照 rocogain / rocochart：scripts/pokemon.js 的 getMoveRequestData 在第一份 request
     生成之前挂两侧。holder 在这里初始化 —— 首发的 SwitchIn 事件早于安装就跑完了，
     不补这一笔，第一次换人时没人知道"上一个在场的是谁"，也就没人可搬运。 */
  installBothSides(battle, source) {
    for (const side of battle.sides) {
      if (!side || side.sideConditions.rocomarkfollow) continue;
      side.addSideCondition("rocomarkfollow", source);
      const state = side.sideConditions.rocomarkfollow;
      if (state && !state.holder) state.holder = side.active[0];
    }
  },

  /* 现扫 sideConditions，只挑"有 markPolarity 且没标 markSlotBound"的那些。
     写死名单会被下一次加印记静默漏掉（铁律 #2 的同一类病）。 */
  movable(dex, id) {
    if (id === "rocomarkfollow") return false;
    const cond = dex.conditions.getByID(id);
    return !!(cond && cond.exists && cond.markPolarity && !cond.markSlotBound);
  },

  /* 槽位上是否有同极的印记已经占着（含跟槽那三枚）—— 占着就不许搬。 */
  polarityBusy(dex, polarity, side) {
    for (const id in side.sideConditions) {
      if (id === "rocomarkfollow") continue;
      const other = dex.conditions.getByID(id);
      if (other && other.markKind === "mark" && other.markPolarity === polarity) return true;
    }
    return false;
  },

  /* 主人下场：把槽位上属于他的持续印记摘进他的袋子（层数取当场那份，不取假设值）。 */
  park(dex, owner, side) {
    if (!owner.m) owner.m = {};
    const bag = owner.m.rocoMarks || (owner.m.rocoMarks = {});
    for (const id in side.sideConditions) {
      if (!this.movable(dex, id)) continue;
      bag[id] = Math.max(1, side.sideConditions[id].stacks || 1);
      side.removeSideCondition(id);
    }
  },

  /* 主人上场：袋子里逐个放回。放回成功了才删那格 —— 让路/失败的一律留着，
     下一次换人再试，搬运不许变成丢弃。 */
  restore(dex, owner, side) {
    const bag = owner.m && owner.m.rocoMarks;
    if (!bag) return;
    for (const id in bag) {
      const stacks = bag[id];
      const cond = dex.conditions.getByID(id);
      if (!cond || !cond.exists || !cond.markPolarity || cond.markSlotBound) {
        delete bag[id];
        continue;
      }
      /* 场上已经有同一枚 ⇒ 袋子那份是旧账，直接并掉。 */
      if (side.sideConditions[id]) {
        delete bag[id];
        continue;
      }
      /* 同极已经占槽 ⇒ 让路（见上面第 ④ 条），不许让 onSideStart 的互斥去踢别人。 */
      if (this.polarityBusy(dex, cond.markPolarity, side)) continue;
      const fake = { id, name: cond.name, rocoMarkStacks: stacks };
      if (side.addSideCondition(id, owner, fake)) delete bag[id];
    }
  },

  onSwitchInPriority: 100,

  onSwitchIn(target) {
    if (!target || !target.side) return;
    const side = target.side;
    const state = this.effectState;
    /* holder 只在这两条路里更新（安装时补首发、之后每次换入场换人），
       所以"谁下场"永远是上一次在场的那只，不会被强制换人/濒死换人带跑。 */
    if (state.holder && state.holder !== target) this.effect.park(this.dex, state.holder, side);
    state.holder = target;
    this.effect.restore(this.dex, target, side);
  },
}
