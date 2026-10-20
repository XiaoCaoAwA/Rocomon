{
  name: "Fengxian Mark",
  /* 奉献（词条 1009）= **队伍级战斗资源**，0–99 点。甲方 2026-10-16 ① 定「奉献不是印记」，
     并当场收回他 2026-10-04 那句「奉献能叠 99 层，属印记不是增益」。
     百科原话：「使己方队伍中所有的「啃咬」和「虫群」技能获得奉献对应的强化效果。」

     这一颗仍然**住在 side 上**（`effectType: "SideCondition"`）—— 他 ① 明说「可以复用现有
     side condition / BattleSide / 同步基础设施」，而"队伍级"那半句语义只有靠 side 才成立：
       · 换宠、倒下都不带走那一本账。`rocomarkfollow.movable()` 现读的是
         `cond.markPolarity && !cond.markSlotBound` ⇒ 摘掉极性那一栏之后它天然不是搬运候选，
         「跟槽不跟宠」从**字段约定**降级成**构造保证**，所以 Node 台 FX-N 那条改成钉行为
         （换下去再换回来、账本逐格原样、替补身上不许长私账），不钉字段名；
       · 场结束由引擎自己清（sideConditions 按场存在）。不许活到下一场 = FX-N「账跟场走」那条。

     ⚠ 载体文件名与 `name` 仍是 fengxianmark / "Fengxian Mark"：那是**基础设施标识**，不是
       "这是一枚印记"的声明 —— Showdown 的 dex 键 = toID(name)（Node 台 FX 组第一条钉着），
       Java 的 `ShowdownLogParser` 拿日志里那个显示名反推同一个键，四条阵营播报的 lang 键也按它拼。
       这一轮改它要连带动 lang / 解析器 / 第 6 步那份同步表，gameplay 一分不长 ⇒ 不动。 */
  effectType: "SideCondition",
  /* 这一行是**这一颗自己**的呈现声明，给 Java 那两道闸看（`RocoScripts.ledger` 读的就是它）：
     「这是洛克自己的队伍级账本 ⇒ 增减的机器行照发，但战斗文字吞掉、那 2 秒停顿也摘掉。」

     为什么非有它不可（第 2 步自己造出来的坑，同批补掉）：0.4.94 起那两道闸的判据都是
     「这条效果在不在印记名册」（`battle/MarkSideWait.java` 的 `MarkCatalog.tracks`、
     `MarkCatalog.isMarkBroadcast`），奉献从名册摘出去之后两处**同时**失效，症状是
     ① 每用一次虫茧战斗停 2 秒 —— 甲方 2026-10-01 报过同一形状（「用完霜降后暂停不动一段时间」），
     ② 屏上冒出一行 `cobblemon.battle.sidestart.ally.fengxianmark` 的原始翻译键。
     ⚠ 它**不是**旧那五栏（markKind、markPolarity、markMaxStacks、markTermId、markArtSrc）
        的替身：不进名册、不上 chip 行、不参与「最多 1 正 + 1 负」互斥、也不生成任何纹理。 */
  rocoLedger: true,

  /* 五档账本的键名（甲方 2026-10-16 Q1 点的名：吸血那一档的字面名就是 `lifesteal`，
     顺带与 `rocogain` 那本 verb=drain 的跨回合吸血账分开 —— 两个名字两本账才是对的）。
     给出侧只往这些键上加**点数**，消费侧只从这些键上读数。 */
  fxKeys: ["lifesteal", "power", "poison", "cost", "combo"],
  /* 总点数上限 = 99（任务书 §三「0/99 … 99/99，以后继续获得还是 99/99，不能变成 100」）。
     上限只有这一个出处：旧的印记封顶那一栏连引用都不留（Node 台 FX-N「上限 99 与总点数同源」）。 */
  fxMax: 99,
  /* 「一档一系数，一个系数一个出处」—— 五个数逐条来自百科五条 desc 原句：
       lifesteal 10  ← skill_000641 虫茧「奉献：获得10%吸血。」
       power     20  ← skill_000633 飞断「奉献：威力+20。」
       cost      -2  ← skill_000640 假寐「奉献：能耗-2。」
       combo      1  ← skill_000634 虫群过境「奉献：获得连击数+1。」
       poison     2  ← skill_000639 捆缚「奉献：敌方获得2层中毒。」
     ⚠ 招式上**不许**再抄一份系数（旧那份 `rocoFengxianValue` 就是第二本账：99 点顶死时账上会变
        990，而屏上要说 99/99）。生成器可以读旧字段做迁移/审计，运行时不消费它。 */
  fxCoef: { lifesteal: 10, power: 20, poison: 2, cost: -2, combo: 1 },

  /* 存储对象上那袋点数（`side.sideConditions.fengxianmark.fx`）。⚠ 别读 effectState：
     side.sideConditions[id] 那个对象没有 effectState（sim/battle.js:411 那次赋值只在处理器代理上），
     读错不报错、每档恒按 0 —— 外部作者的焚烧烙印就是这么被量出来的（铁律 #36）。 */
  fxOf(state) {
    if (!state.fx) state.fx = { lifesteal: 0, power: 0, poison: 0, cost: 0, combo: 0 };
    return state.fx;
  },

  /* 这一次想给几点：点数写在招式上（`rocoFengxianTimes` = 百科「获得 N 次奉献」那个 N）。
     没带的那律按 1 点算（同极互斥让路、以后别处补发都是这一档）。 */
  fxWish(sourceEffect) {
    const n = sourceEffect && sourceEffect.rocoFengxianTimes;
    return typeof n === "number" && n > 0 ? n : 1;
  },

  /* 给完之后的总点数：min(99, 现有 + 想要的)。一次给完只发一条带总值的行
     （铁律 #22：一条阵营增减行在 Cobblemon 那边固定停 2 秒，按点发就是按点罚）。 */
  fxTotal(sourceEffect, current) {
    return Math.min(this.fxMax, (current || 0) + this.fxWish(sourceEffect));
  },

  /* 把这一次奉献记进账本。**记的是点数，不是收益值**（甲方 2026-10-04 的 C3 档「次数」+
     10-16 的「每型一次 +1 点」），而 `points` 是调用方算好的**实收点数**（顶格那一格只收剩下的
     那点）⇒ 五档之和恒等于总点数，屏上「奉献 N/99」与账本不会各说一套。
     没带档名的、或档名不在这五档里的，就当这一格只叠点数不加档：不报错，也不瞎给。 */
  fxAdd(state, sourceEffect, points) {
    const bag = this.fxOf(state);
    const key = sourceEffect && sourceEffect.rocoFengxian;
    if (!key || this.fxKeys.indexOf(key) < 0) return bag;
    bag[key] += points;
    return bag;
  },

  /* 消费侧唯一入口：**点数 × 这一档的系数**。结算链固定三步 ——
       招式：哪一档 + 几次 ⇒ 账本：这一档的系数 ⇒ 结算：读 fxCoef ⇒ 得到收益。
     ⚠ 数据对象上的辅助函数在处理器代理上没有镜像（铁律 #33），所以 battle 与宝可梦都从参数递进来；
        状态从 `pokemon.side` 上现取，不从 this 上摸（铁律 #36 那一半）。
     ⚠ `poison` 那一档**只记账、本轮不结算**（甲方 C4 暂定）：现在能落的毒没有"层"这个数据模型，
        所以绝不许把点数换算成两次毒状态、也不许换算成剧毒 —— 等找到现有可复用的毒层机制再落地。
        消费侧因此一条都不读 `poison`。 */
  fxBonus(battle, pokemon, key) {
    if (!pokemon || !pokemon.side || !pokemon.side.sideConditions) return 0;
    const state = pokemon.side.sideConditions.fengxianmark;
    if (!state || !state.fx) return 0;
    return (state.fx[key] || 0) * ((this.fxCoef || {})[key] || 0);
  },

  /* 「能耗−2」那一档改的是价格，价格算在 rocoenergy 那边：它遍历阵营的侧条件、挨个问
     rocoModifyMoveCost（和特性改价那一条同一个键名 —— 两边都是"这一只/这一侧要改价"，
     方向都是能量问条件；天气用的那个 modifyMoveCost 是**全场**那一档，名字故意分开）。
     这里**只回加数**（点数 × 这一档的系数 = 点数 × −2），夹下限由调用方做（下面那一栏就是它要的声明）。 */
  rocoModifyMoveCost(battle, pokemon, move, cost) {
    if (!move || !move.rocoFengxianUser || !pokemon || !pokemon.side) return cost;
    return cost + this.fxBonus(battle, pokemon, "cost");
  },

  /* 这一栏是给 `rocoenergy.applyCostMods` 那把下限闸用的**能力声明**（甲方 2026-10-16 §五）：
     「奉献那一档是减价，队伍资源可以把一招付到免费 ⇒ 它参与的那一次允许落到 0」。
     ⚠ 它只说"允许"，不说"这次发生了"：是否参与由算价链按 `c !== before` 现判（§五.4），
        所以没有奉献点数、或这招没写 `rocoFengxianUser` 时，下限仍是原来的 1。
     ⚠ 它**不是** `rocoLedger` 的替身，也不复用那颗的语义：`rocoLedger` 管的是呈现（战斗文字吞掉、
        2 秒停顿摘掉），这一栏管的是算价下限 —— 一个键一种口径（铁律 #38），合在一起迟早互相绑架。
     ⚠ 全局 `COST_MIN` / `NATIVE_MIN` 一个字没动（§五.3 明令）。 */
  rocoCostFloorZero: true,

  /* 「啃咬」那句「每被影响1次，能耗永久+1」（甲方 2026-10-04：每给一点奉献就 +1，永久）。
     给点的那一刻按**整队**扫一遍（词条 1009 说的是"己方队伍中所有的「啃咬」和「虫群」"），
     谁盘上有带 rocoFengxianRise 的招就在它的个体账上记一笔。
     账写在 pokemon.m 上是有原因的：那是个体身上唯一活得过换人的袋子
     （sim/pokemon.js:92 全引擎只在那一处建 m，换场不重建 —— 见 rocomarkfollow 那份注释）。
     ⚠ 这一笔与奉献那本账**是两本账**（任务书 §十四）：`fxRise` 是"啃咬被影响过几次"的永久涨价，
        `fx.cost` 是"当前奉献给了几点能耗减免"的即时减价 ⇒ 驱散奉献不会把涨价退回去，
        退回去就不是百科那个「永久」。 */
  fxRiseNote(side, gained) {
    if (!side || !side.pokemon || !gained) return 0;
    let touched = 0;
    for (const mon of side.pokemon) {
      if (!mon || !mon.moveSlots) continue;
      for (const s of mon.moveSlots) {
        if (!s) continue;
        const mv = side.battle.dex.moves.get(s.id);
        const rise = mv && mv.rocoFengxianRise;
        if (!rise) continue;
        if (!mon.m.fxRise) mon.m.fxRise = {};
        mon.m.fxRise[s.id] = (mon.m.fxRise[s.id] || 0) + rise * gained;
        touched++;
      }
    }
    return touched;
  },

  /* 账本每变一次报一行给 Java：{@code |-rocofx|p1|<总点数>|<上限>}。
     ⚠ **只报点数与上限两个数，不报收益**：吸血 10% / 威力 +20 / 能耗 −2 这些系数只有一个出处 =
       上面那颗 `fxCoef`（甲方 2026-10-16 §六.4「不得将收益系数复制进 Java」），而屏上那句
       「奉献 N/99」里的 99 也只能从这一行来 —— `fxMax` 同一条理由，两边各写一份迟早漂。
     ⚠ **排在账本改完之后**（`fxAdd` 与 `stacks` 都已落定才调）：Java 那一侧按这一行整表替换，
       早发一拍客户端就显示旧账（§六.5「服务端先完成账本修改，再发送同步」）。
     ⚠ 这条行**不是印记快照**：它按阵营（`side.id` = p1/p2）报队伍级那一个数，
       不经 `BattleMarksS2CPayload`、不进 `MarkCatalog`、不带极性/槽位/贴图（§六.1/§六.3）。
     ⚠ 身份键用 `side.id` 而不是 `side` 对象：后者会被渲染成「p1: 玩家名」，而名字两边语言不同、
       换人也会变（能量那条按 PNX 认槽位踩过同一颗坑，见 EnergySync.slotOf 那段）。 */
  emitLedger(side, total) {
    /* `this` 在这里是**数据对象**（调用方写的是 `this.effect.emitLedger(...)`，与上面
       `fxTotal` / `fxAdd` 同一颗 receiver）⇒ 上限直接读 `this.fxMax`，不许写 `this.effect.fxMax`：
       数据对象上没有 `effect` 那一面镜子，写错不报错、只是把 undefined 发出去（铁律 #33/#36 那一族）。 */
    side.battle.add("-rocofx", side.id, total, this.fxMax);
  },

  onSideStart(side, source, sourceEffect) {
    /* 闸=关 ⇒ 洛克那一族一样都不许落地（甲方 2026-10-05 那句「关=全部还原」里唯一没跟闸的那一格：
       改道与胶囊跟着闸了，落印没跟）。判定只问那一座桥（0.4.120 那座，唯一出处），
       桥断=默认开着，与那座桥自己那条 `!== false` 同一侧；这里不留第二份口径（铁律 #38）。
       返回 false ⇒ 引擎自己把这一格摘掉（sim/side.js:238 singleEvent("SideStart") 假 ⇒ delete + 不发播报）。 */
    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (gateNow && gateNow.exists && typeof gateNow.rocoOn === "function"
        && gateNow.rocoOn() === false) return false;
    /* 旧这里有一段"同极印记互相挤掉"（词条 3010 的最多 1 正 + 1 负）。奉献既然不算印记，
       它就不占极性槽、也不挤别人 ⇒ 整段摘掉，Node 台 FX 那条翻成「再来一枚正面印记挤不掉奉献」。
       摘掉的不只是行为：`this.effect.markKind` 那一问以后也永远读不到东西，留着就是死代码。 */
    const total = this.effect.fxTotal(sourceEffect, 0);
    this.effectState.stacks = total;
    this.effect.fxAdd(this.effectState, sourceEffect, total);
    this.effect.fxRiseNote(side, total);
    this.add("-sidestart", side, this.effect.name, total);
    /* 账已经落定了 ⇒ 这一行报的是**改完之后**的那个数（§六.5）。 */
    this.effect.emitLedger(side, total);
  },

  /* 已经有奉献时往上叠：总点数按 min(99, 现有 + 想要的)，那一档只收**实收**的差额。
     顶格之后整笔拒收（返回 false ⇒ 引擎不发第二条行，也不涨账）。 */
  onSideRestart(side, source, sourceEffect) {
    /* 闸=关 ⇒ 见 onSideStart 那段：两处判定逐字同一份口径（桥是唯一出处，铁律 #38）。 */
    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (gateNow && gateNow.exists && typeof gateNow.rocoOn === "function"
        && gateNow.rocoOn() === false) return false;
    const before = this.effectState.stacks || 0;
    if (before >= this.effect.fxMax) return false;
    const total = this.effect.fxTotal(sourceEffect, before);
    this.effectState.stacks = total;
    this.effect.fxAdd(this.effectState, sourceEffect, total - before);
    this.effect.fxRiseNote(side, total - before);
    this.add("-sidestart", side, this.effect.name, total);
    this.effect.emitLedger(side, total);
    return true;
  },

  /* 摘掉（驱散 / 换场 / 账跟场走）= 报一次 0，让 Java 那一侧整表替换掉旧显示。
     ⚠ 这一行不能省：只靠"客户端把 UI 藏起来"冒充清账（§六.2），下一场第一包之前屏上就是旧数。 */
  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
    this.effect.emitLedger(side, 0);
  },
}
