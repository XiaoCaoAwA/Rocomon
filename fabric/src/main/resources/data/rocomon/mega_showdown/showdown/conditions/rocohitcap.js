{
  name: "Roco Hit Cap",
  /* 命中底座（第 11 枚系统底座）。甲方 2026-10-09 那句：
     「能不能在洛克战斗系统中直接隐藏提升或者降低躲避率和命中率的技能和特性」
     + 本轮指令「完成审计后，优先采用**仅在洛克玩法开启时生效**的规则层处理」。

     这一颗只管**第二条来路**。引擎里那把尺有四条（全部现读 _probe/sdmsd120，不是照名字推）：
       sim/battle-actions.js:858  基数 = move.accuracy
                          :882   runEvent("ModifyAccuracy", 守方, 攻方, 招式, accuracy) ← 这里
                          :891/901  move.ignoreAccuracy / move.ignoreEvasion 两道开关
                          :899/909  boosts.accuracy − boosts.evasion（夹 ±6，×(3+n)/3 或 ×3/(3−n)）
                          :929   runEvent("Accuracy", …)                    ← 故意不碰，见下面
                          :937   randomChance(accuracy, 100)，不中发 -miss
     （多段招 :1149-1199 是同一套尺的另一份实现，读的还是那两格段位 + 那两个事件。）

     为什么是 priority -100：sim/battle.js:705-708 的 resolvePriority 读的是
     `${callbackName}Priority` ⇒ **两个名字各要一份**（少写 onFoeModifyAccuracyPriority 那一支
     就按 0 排，会跑到 wonderskin 前面被它盖回去）。现读那几族的档位：
     wonderskin=10、snowcloak/sandveil/tangledfeet=-1、compoundeyes/hustle 的 onSourceModifyAccuracy
     与 gravity 那份场地条件都是 0 ⇒ 我们排在链尾。
     交回的是 move.accuracy 那份**作者写的基数**（不是乘一笔），所以同一次问命中侧与守侧各命中一次
     也还是同一个数 —— sim/battle.js:745-753：侧条件在守方那一侧查 onX、在攻方那一侧查 onFoeX，
     两侧都挂了就会各跑一次，这点必须先想清楚再写（写成 ×3/5 就是乘两次）。

     ⚠ **光交回基数不够，这一格是 2026-10-09 量出来的**（0.4.187 那句"链尾交回 ⇒ 前面谁都乘不动"
     只对"直接 return 数字"那一族成立，奇异皮肤就是那一族，所以我拿它当载体时判据绿而结论错）：
     `sim/battle.js:686-693` —— handler 的返回值先进 relayVar，**整条链跑完之后**才统一
     `relayVar = this.modify(relayVar, this.event.modifier)`；而 毅力/复合眼/沙隐/雪幕/纠缠之足
     那一族走的都是 `chainModify`（`battle.js:1903-1911`：只往 `event.modifier` 上累乘、
     **自己不返回数**），所以它们那一笔会在我们交回 90 之后才落上去 ⇒ 实测 90 变 72。
     ⇒ 下面那行 `event.modifier = 1` 就是补这一笔，**归零**而不是"再乘一次"。
     这个写法不是发明的：引擎自己那颗 `finalModify`（`battle.js:1953-1957`）就是
     `modify(relayVar, this.event.modifier)` 紧跟 `this.event.modifier = 1`。
     `this.event` 是 runEvent 在 :579 新建、:695 复原的**栈式局部对象** ⇒ 归零只影响这一条链。

     只中和"比率"这一笔：`typeof move.accuracy !== "number"` 直接原样交回 ⇒
     我们那 118 条洛克招（全钉 accuracy: true = 必中）与原生里本来就写必中的那批一个字不变。

     ⚠ 故意没碰的那条（别哪天当成漏修，也别顺手"统一"进来）：:929 的 runEvent("Accuracy") 那一族
     （minimize / telekinesis / glaiverush / noguard / flashfire 把命中钉成"必中"）不收 ——
     引擎在 :918-927 先把 `target:"self" && category:"Status"` 那批原生状态招钉成 true，
     照搬 move.accuracy 会把「原生自指状态招本来必中」改成"会失手" = 动原生对局，超出这句的范围。

     闸的口径只有一份：问 rocoenergy 那座桥的 rocoOn()（0.4.120 的唯一出处，铁律 #38），
     这里不去读 globalThis.__gbRocoOn 本身。桥断了照旧站洛克那一侧，与那座桥同方向。 */
  effectType: "SideCondition",

  /* (battle, accuracy, move) → 该交回的数；undefined = 这一问不归我管。
     按铁律 #33：处理器里的 this 是 Battle 的事件代理，**数据对象自己挂的方法在代理上没有镜像**
     ⇒ 上下文当第一个参数递进来，调用写成 this.effect.capAccuracy(this, …)。 */
  capAccuracy(battle, accuracy, move) {
    const en = battle.dex && battle.dex.conditions.get("rocoenergy");
    if (en && typeof en.rocoOn === "function" && !en.rocoOn()) return;
    if (!move || typeof move.accuracy !== "number" || move.accuracy <= 0) return;
    /* 见上面那条 2026-10-09 的实测：不把这把累乘归零，前面 chainModify 那一族那一笔
       会在我返回之后才落到数上（90 → 72）。 */
    if (battle.event) battle.event.modifier = 1;
    return move.accuracy;
  },

  onModifyAccuracy(accuracy, target, source, move) {
    return this.effect.capAccuracy(this, accuracy, move);
  },
  onModifyAccuracyPriority: -100,

  onFoeModifyAccuracy(accuracy, target, source, move) {
    return this.effect.capAccuracy(this, accuracy, move);
  },
  onFoeModifyAccuracyPriority: -100,

  installBothSides(battle, source) {
    for (const side of battle.sides) {
      if (!side || side.sideConditions.rocohitcap) continue;
      side.addSideCondition("rocohitcap", source);
    }
  },

  /* 不发 -sidestart：系统底座，不是玩家看得见的印记（同 rocochart / rocogain / rococritzero），
     所以也不进 MarkCatalog 名册、不上 chip 行 = 铁律 #22 那本账没被撑开。 */
}
