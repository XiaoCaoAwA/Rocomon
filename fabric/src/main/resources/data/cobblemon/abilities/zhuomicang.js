{
  name: "Zhuomicang",
  /* 捉迷藏（洛克王国世界 skill_000039 / game_id 200116，宿主 = 大耳帽兜 pet_000110、
     帽兜娃娃 pet_000111、雪影娃娃 pet_000112 —— 三条都是 冰|萌，现读 _probe/nrc/harvest/entries.json）。
     百科原文逐字：「使敌方获得冻结时，也会使其获得全技能能耗+1。」
     ⚠ 这一条**没有**「自己入场时敌方获得 2 层冻结」那半句 —— 那是 抓到你了 skill_000219
       （宿主 = 雪影冰灵 pet_000546）的前半。两句都在的那份是它，捉迷藏只有后半（现扫
       Module_Pets_data_Skills.lua.txt 与 entries.json 两份都是单句），别哪天照记忆给它加上。
     ⚠ 2026-10-10 甲方定的三条口径，逐条落在下面两颗函数里：
       · 每次成功触发 +1（成功 = 冻结真落地/层数真涨，不是回调次数 —— 见 conditions/freezemark.js 那两笔）
       · 挂到本场战斗结束；冻结被解除、敌方换宠都**不**清掉
       · 走 rocoenergy.applyCostMods 那条现成的改价缝，不另开第二本能耗账
     ⚠ 2026-10-11 甲方又给了一格**关着洛克玩法时**的效果（他那句原话照抄在下面那颗
       onSourceAfterSetStatus 的注释里）⇒ 这一枚从此**两种闸位各有一句效果**，
       所以补了 rocoNativeDesc：关着时屏上那句介绍跟着换（0.4.204 那一套第二句的通道）。 */
  num: -20261010,
  rating: 3,
  desc: [
    "Zhuo Mi Cang (Roco Kingdom, skill_000039): whenever this Pokemon makes the foe gain Freeze",
    "Mark, that foe's side gains +1 energy cost on every move, one step per successful application,",
    "until the battle ends. Dispelling the freeze or switching the foe does not take the surcharge",
    "away. The price is paid through rocoenergy's own cost chain, so caps and every other",
    "discount/upcharge (湿润印记 / 天气 / 奉献 / 冻结算价) keep applying on top of it.",
  ],
  shortDesc: "每使敌方获得一次冻结，敌方阵营全技能能耗 +1，持续到本场战斗结束。",
  rocoBattleSide: "roco",  /* 给敌方阵营挂 freezecharge 那枚罚单，读的是 rocoenergy 的改价账；闸=关时洛克的冻结根本不落 ⇒ 原生对局里什么都不做 */
  rocoNativeDesc: true,    /* 甲方 2026-10-11：关着玩法这一枚**有新效果**（掉速度一档），介绍不能再挂百科那句能耗账 */

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  /* 这颗钩子是**被问**的，不是主动监听的 —— 与 0.4.107「能量问特性」(rocoModifyMoveCost)、
     0.4.124「萌化问特性」(menghuaUnbounded) 同一条形状：机制侧只留一个问句，作者给自己家的
     特性加同类"落地时给对面记一笔账"不用回来改冻结印记（开放编辑那条红线）。
     问的人 = conditions/freezemark.js 的 askLanded，它只在"落地成立"之后才问：
       · 免疫（冰系守方）那一支 onSideStart 返回 false ⇒ 不问
       · 闸=关 ⇒ 一枚洛克印记都不落 ⇒ 不问
       · 层数已封顶时 onSideRestart 返回 false ⇒ 不问（这一次敌方没有"获得"更多冻结）
     参数形状照铁律 #33：处理器代理当第一个参数递进去（数据对象自己挂的方法在代理上没有镜像），
     阵营从它身上现取。 */
  rocoMarkLanded(handler, foeSide, source, markId) {
    if (markId !== "freezemark" || !foeSide) return;
    /* 挂不上就什么都不做：addSideCondition 在"槽上已有 + 自己没有 onSideRestart"时会交回 false，
       下面那颗条件是有 onSideRestart 的，所以正常路径永远是 true；这里不额外补第二本账。 */
    foeSide.addSideCondition("freezecharge", source);
  },

  /* ── 关着洛克玩法（宝可玩法）那一侧：甲方 2026-10-11 给的口径，逐字 ──
     「当持有者成功使对手陷入冻结时，额外令对手的速度降低 1 级。同一目标每场对战最多通过该特性
      触发一次，避免反复冻结造成过强的速度压制。（切换精灵后又换回去还是能触发速度降低）」
     落法三条，各自有出处：
       · **缝**：sim/pokemon.js:1344 状态真落地之后跑 runEvent("AfterSetStatus", 挨打的, 来源, 来源效果, 状态)，
         而 sim/battle.js:742-744 会把 `onSourceAfterSetStatus` 从**来源那一只的特性**上收进来 ⇒ 挂这一支。
         （挂 `onAfterSetStatus` 就长错对象了：那一支的 target 是挨打的那只，官方 synchronize 用的正是它。）
       · **"最多一次"没有第二本账**：这份引擎的 setStatus 对"已经带着状态"的守方交回 false
         ⇒ 冻着的时候根本不会再落地，所以一次冻结 = 一次触发是结构给的。
         他要的"换回去还能触发"落成的形状 = **解冻之后被重新冻住会再掉一级**（同一只第二次被冻住
         在 Cobblemon 里就是"重新被击倒风险 + 再掉一档"，不是一句 bug）。
         ⚠ 要改成硬夹一次（解冻后再冻也不给第二级）= 在挨打那只身上记一枚 `pokemon.m`，**一行**，等他一句话。
       · **不写第二份判定**：这一支摸的是原生段位（battle.boost ⇒ 发一条原生 |-unboost|，屏上看得见的
         那句"速度降低了！"），完全不碰洛克的账 ⇒ 不用问闸；而且闸=开时 `rocoenergy.onSetStatus`
         把 `frz` 整条改道成洛克的冻结印记（那颗不分辨守方是谁）⇒ 原生 frz 在洛克玩法里压根不落，
         这一支永远撞不到。多写一句问闸就是死代码（沙盒 ABR 那条反向判据钉这一点）。
     免疫与"打空"那一档不用补：setStatus 没落地 ⇒ 事件根本不派发。 */
  onSourceAfterSetStatus(status, target, source) {
    if (!target || !status || status.id !== "frz") return;
    /* 他那句「发动时播一句『XX 的特性发动了！』」= 一条 `|-ability|` 机器行。通路是量出来的
       （三份 javap 读数留在 `_probe/tmp_254_*.txt`）：
       · `-ability` 注册成 `AbilityInstruction`（`ShowdownInterpreter.updateInstructionParser` 里那条
         `ldc "-ability"`），它体内**无条件**走 `broadcastAbility` → `dispatchWaiting(0.5f)` →
         `battleLang("ability.generic", 第1段那只的名字, effect.getTypelessData())` → 黄字上屏；
       · `getTypelessData()` = `rawData.substringAfter(type.prefix).trim()`，而第 3 段**不带 `ability:`
         前缀**时 `Effect.Companion.parse` 落到最后一支 `pure(...)`（不查特性注册表 ⇒ 不会因为
         "这不是一个真特性名"而抛，18~274 那一段整个被 try/catch 包住），PURE 的 prefix 是空串
         ⇒ 交回的就是我们写的原文。所以第 3 段写他那半句、主语（第 1 段）写持有者 = 屏上
         逐字「大耳帽兜的特性发动了！」，**零 Java**（旧备忘里那两档 A/B 是当时少测了这条，已就地翻）。
       · 副作用查过：那颗 instruction 还会 `minorBattleActions.put(uuid, msg)`，而那张表全 jar
         **只有写方、没有读方**（现扫 40 颗 instruction 在写、渲染端一处不读）⇒ 屏上不多一格。
       ⚠ **同一回合屏上原来会有两句**：引擎在 `sim/battle.js:1637` 会为"特性来源的段位变化"
       自己再补一条 `|-ability|被 boost 的那只|特性名|boost`（只认 `effectType === "Ability"`，
       而下面那颗 `this.boost` 递的正是本特性）。经我们自己那颗
       `ShowdownInterpreterAbilityNameMixin`（0.2.x 起就在，把 `getTypelessData()` 过一遍
       `cobblemon.ability.<id>`）之后那句是中文的「**被冻住那只的捉迷藏！**」= 与本句主语不同。
       ⇒ **甲方 2026-10-12 定的那一格：「那句播报留一句」**，留的是他这句（主语 = 持有者），
         压掉的是引擎那句。压法 = `Battle#boost` 的第 5 参 `isSecondary` 递 `true`
         （现读 `sim/battle.js:1584/1603`：`boosted` 的初值就是它，而 `:1637` 那一问要
         `!boosted` ⇒ 引擎不再补；`:1641` 那条 `|-unboost|` 照发，段位行与"速度降低了！"一字不少）。
       ⚠ 为什么不是"把 `effect` 换成 `status`"：那样 `:1646/1649` 两支会换一条路走，
         来源这一笔就说成"是冻结造成的"而不是"是特性造成的"（谎报来源），而且**该多打的那条
         0 步那一行一样会多** —— 两档里 `isSecondary` 是唯一不撒谎的一档。
       ⚠ 这一档换来的代价（量出来的，不是猜的）：**对面速度已经在 -6 时再被冻住**，
         `:1646` 那一支（`isSecondary || isSelf`）会补一条 `|-unboost|…|spe|0`，
         屏上读作"什么也没发生"那一类（0.4.187 避过的形状）。旧写法在那一格是**完全静默**，
         但那是在"已经有两句播报"的前提下静默。⇒ 屏上从第 7 次掉段起会多这一行，别按 bug 报。 */
    this.add("-ability", source, "特性发动了");
    this.boost({ spe: -1 }, target, source, this.effect, true);
  },
}
