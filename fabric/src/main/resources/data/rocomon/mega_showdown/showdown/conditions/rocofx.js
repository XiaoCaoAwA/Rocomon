{
  name: "Roco Fx",
  /* 效果模板（第 9 枚系统底座，甲方 2026-10-04 点的 A 档：「开放印记/增益/场地/特性技能编辑，
     不要后面搞一个新机制就需要重新写模组」）。
     这一枚**自己没有任何机制**：它只是把已经跑通的缝按一个名字表串起来，让招式/特性/条件
     只填一张声明表（`rocoFx: {...}`）就能出效果，作者不用写处理器、不用碰 Java。

     为什么现在能这么做（现读的账，不是设计愿望）：
       印记 / 招式 / 特性 / 克制表 四套数据已经是全开放的（MSD + Cobblemon 的 listResources 门不锁命名空间）；
       要动 Java 的只剩「屏上要多画一种元素」和「要一个新界面」两类 —— 那两类走 B/C 档，不在这份里。
       所以这一份要解决的是**同一句话被抄了八遍**：
       号位加成、应对分支、吸血、自增益、奉献、换盘、回能、萌化……每条招都在自己的 onHit 里
       重写一遍"拿 battle → 查条件 → 判空 → 调函数"。合并成一份之后，加一种句式 = 在这里加一个 verb。

     ⚠ 三条纪律，写之前先看：
       1. 这里**不许出现 this.effectState / this.add**：这些函数是从 dex 拿到的数据对象上调的，
          不是处理器代理（铁律 #33）。所有上下文都从参数进来，battle 也当参数递。
       2. 顺序是**语义的一部分**，不许在 verb 里自己排：先扣血类（heal/energy 是自己的收益，
          对面挨打之前给还是之后给，玩家看到的顺序不同）→ 段位 → 印记 → 账本 → 换盘 → 离场。
          需要"应对成功才给"的分支由调用方（rococounter 那道闸）决定要不要调 apply，这里不判。
       3. 每个 verb 都要有**判据**（Node 台 FX2 组按真引擎量），没有判据的 verb 不许加。 */
  effectType: "SideCondition",

  /* 内置 verb 的名单 —— 这一行**不是注释，是作者侧契约**：
     `rocoFx` 里的键先按这张名单查内置，查不到的那一半才去问"有没有人注册过这个效果"
     （见下面 runCustom）。所以自定义效果**不许占用**这些键名 —— 占用了不报错，
     只是作者那份处理器一辈子不会被调到（同一条静默病，铁律 #32 / #41 都在这族上结过案）。
     ⚠ 这份名单和 Node 台 FX2/FX3 两组绑死：加一个 verb 就得同时补判据，否则那两条一起红。 */
  BUILTIN_VERBS: ["boost", "clear", "combo", "comboActor", "drain", "drainOnce", "energy",
                  "fengxian", "heal", "hpBelow", "mark", "menghua", "power", "retreat", "steal", "swap"],

  /* 出手**之前**那一半：改的是这一招自己（威力/段数/本次吸血）。
     为什么单独一格 —— 引擎在 runMove 里先跑 ModifyMove 再算伤害，所以这三样必须在这里改，
     放进 onHit 就变成"打完才生效"（撕咬那格量过：段数在 onHit 里改，那一发还是基线段数）。
     ⚠ power 走的是 `move.basePower += N`：改的是 getActiveMove 出来的**那份克隆**，
     所以它只活这一次出手（dex 缓存里那条招是冻住的，写它会 TypeError —— 记忆那条）。 */
  PRE_KEYS: ["power", "combo", "drainOnce"],

  preMove(battle, pokemon, move) {
    const spec = move && move.rocoFx;
    if (!spec || !pokemon) return;
    /* 「若自己的生命低于X%，本次技能连击数+N」那一类：整张表按这一个闸门走
       （撕咬的 spec 里只有 combo，没有别的 verb，所以"整张表"和"这一档"是同一件事）。
       ⚠ 「三处同改，定一处为准」（甲方 2026-10-16 第 4 步）之后这一格的身份要说清：
         · 这一行写的是**招式自带**的那份声明（`rocoFx.combo`，撕咬/变肤那一族用它），
           跑在 `sim/battle-actions.js:552` 的 singleEvent 里，比段数权威那颗**早**；
         · 权威那颗（`conditions/rocogain.js` 的 `onModifyMove`，:574）读回来的是本行改过的值，
           所以两条**叠加但不重复** —— 一个是这招自己写的，一个是阵营账本给的加数；
         · 奉献那一档**不许挪到这里**：它按 `rocoFengxianUser` 点名才给，且每次出手现读，
           那颗已经长在 rocogain 的求和里，这里再读一遍就是本步要消掉的第二条并行路。 */
    if (spec.hpBelow && !(pokemon.hp > 0 && pokemon.hp * 100 < pokemon.maxhp * spec.hpBelow)) return;
    if (spec.power) move.basePower = (move.basePower || 0) + spec.power;
    if (spec.combo && move.multihit) move.multihit += spec.combo;
    if (spec.drainOnce) {
      const g = battle.dex.conditions.get("rocogain");
      if (g.exists && g.addDrainOnce) g.addDrainOnce(battle, pokemon, spec.drainOnce);
    }
  },

  /* 命中**之后**那一半。who = "self" 时作用在出手方身上（词条里"自己获得…"那一档），
     其余一律作用在 target 上（对面被打那一档）。target 可能是 undefined（自己指向自己的招）。 */
  apply(battle, source, target, move, who) {
    const spec = move && move.rocoFx;
    if (!spec || !source) return;
    const foe = who === "self" ? source : (target || source);
    const side = (mon) => (mon && mon.side) || null;
    const cond = (id) => battle.dex.conditions.get(id);

    if (spec.heal) {
      const amount = Math.floor(foe.maxhp * spec.heal / 100);
      battle.heal(amount || 1, foe, source, move);
    }
    if (spec.energy) {
      const en = cond("rocoenergy");
      if (en.exists && en.addEnergy) en.addEnergy(battle, foe, spec.energy);
    }
    if (spec.steal) {
      /* 「偷取敌方N能量」：对面不够就只搬剩下的那点（勾魂/掠夺那一档）。
         两个方向都从**自己**这一侧走 —— foe 在这里是"被偷的那一方"，所以 who 要给 target。 */
      const en = cond("rocoenergy");
      const from = who === "self" ? target : source;
      const to = who === "self" ? source : target;
      if (en.exists && en.addEnergy && en.getEnergy && from && from.isActive && from.hp && to) {
        const got = Math.min(spec.steal, en.getEnergy(battle, from));
        if (got > 0) en.addEnergy(battle, from, -got);
        if (got > 0) en.addEnergy(battle, to, got);
      }
    }
    if (spec.boost) {
      /* 一律走 battle.boost 而不是 pokemon.boostBy：后者只改字段不发机器行，
         屏上那排段位格子和战斗文字都不会跟着动（0.4.82 量过的）。 */
      battle.boost(spec.boost, foe, source, move);
    }
    if (spec.mark) {
      /* 层数一次给完、走 addSideCondition，让印记自己的免疫判定 / 同极互斥 / 封顶三道闸照常跑
         （铁律 #22：一条 -sidestart 在 Cobblemon 那边固定停 2 秒，按层发就是按层罚）。 */
      const s = side(foe);
      if (s && (!foe.hp || !target || target.hp)) s.addSideCondition(spec.mark, source, move);
    }
    if (spec.fengxian) {
      /* 奉献这一档**不是印记**（甲方 2026-10-16 ①），所以它不借上面那个 `mark` verb：`mark` 的作用方
         跟着 `who` 走（对面挨刻），而奉献按词条 1009 永远记在**出手方这一侧**（「使己方队伍中所有的…」）。
         两条分开才表达得出捆缚那种"给对面挂两层中毒印记、同时给自己记一点奉献"。
         给哪一档、给几点都不在这里抄第二份 ⇒ 只把这一招当 sourceEffect 递过去，
         由账本自己读 `rocoFengxian` / `rocoFengxianTimes`（铁律 #38：一个数一个出处）。 */
      /* ⚠ 计量单位是**一次使用**，不是"每一击"：百科五条给出侧都写「获得1次奉献」，
         而 onHit 在连击招上是每击调一次（真引擎现量：2连击 的虫群过境一次出手发两条 -sidestart、
         账上记 2 点 —— Node 台 3c 那条钉着）。印记族可以天然每击一层，因为那族句式明写
         「每次连击使敌方获得N层」；奉献没有这一句 ⇒ 第二击起不重复记帐。
         判据用引擎自己维护的 `move.hit`（`sim/battle-actions.js:1134` 每击进一次循环就赋值，
         单次命中的招恒为 1），不新造一份"这次出手记过没有"的私有状态，也不往 dex 那条招上写字。 */
      const s = side(source);
      const m = cond("fengxianmark");
      /* 守卫只挡这一格，不 `return` 整个 apply：同一张表里后面的 verb（驱散、离场、自定义效果）
         该不该跟着连击重复，是它们各自的判据，不该被奉献这一档替它们决定。 */
      if (s && m.exists && !(move && move.hit > 1)) s.addSideCondition("fengxianmark", source, move);
    }
    if (spec.drain) {
      const g = cond("rocogain");
      if (g.exists && g.setDrain) g.setDrain(battle, foe, spec.drain);
    }
    if (spec.comboActor) {
      const g = cond("rocogain");
      if (g.exists && g.addCombo) g.addCombo(battle, foe, spec.comboActor);
    }
    if (spec.menghua) {
      const mh = cond("menghua");
      /* 对面没得退就当这半条没触发（减伤/回血是本体那半条，照吃，不整招失败）。 */
      if (mh.exists && mh.huadiePrevo && mh.huadieApply && mh.huadiePrevo(battle, foe)) {
        mh.huadieApply(battle, foe);
      }
    }
    if (spec.swap) this.swapSlots(foe, spec.swap);
    if (spec.retreat) {
      if ((spec.retreat === "self" || spec.retreat === "both") && source.hp && battle.canSwitch(source.side)) {
        source.switchFlag = move.id;
      }
      if (spec.retreat === "foe" || spec.retreat === "both") {
        if (target && target.hp && battle.canSwitch(target.side)) target.forceSwitchFlag = true;
      }
    }
    if (spec.clear) this.clearConditions(battle, spec.clear, source, target, move);
    /* 内置那一半跑完，才轮到作者注册的效果（甲方 2026-10-04：「添加可以自定义特殊效果的接口」）。
       放在最后是有理由的：内置那些 verb 里包含"把层数吃掉"的驱散与离场，自定义效果要读的账
       多半是它们改完之后的状态；真要反过来排，得先想清楚上面那格 食腐/焚毁 的先后判据怎么写。 */
    this.runCustom(battle, "fxApply", [battle, source, target, move], spec, who);
  },

  /* 自定义效果的分派：一个效果 = 一份条件文件，键名 = 文件名。
     作者侧形状（完整例子在 docs/handoff/12 §4.6，活体在 _probe/huohua_pack/ 那两份）：
       data/<他自己的 ns>/mega_showdown/showdown/conditions/<效果名>.js
         { name: "<效果名>", fxApply(battle, source, target, move, val, who) { ... } }
     招式侧：rocoFx: { <效果名>: <任意值> } —— 这个值原样递给作者的 val，模板一个字都不解释，
     所以"每层给多少 / 给哪一方"这类参数由作者自己定形状（内置 verb 才有固定形状）。

     三条现读的依据，不是"应该可以"：
       · `battle.dex.conditions.get(id)` 这条查找在**结算路径上已经在跑** ——
         下面的 clearConditions 就靠它逐个捞对面槽上的条件，包括外来包那几枚（#167 真机验收过）。
       · MSD 那扇门 `listResources("mega_showdown/showdown/conditions")` 不锁命名空间
         （沙盒「门」那 12 条是从 MSD 产物 javap 现读的），外来包的条件本来就进得了表。
       · ⚠ 表的键**只有文件名**（命名空间被丢掉）⇒ 与在册任何一枚条件重名会静默互相盖，
         所以"不撞内置 verb / 不撞在册条件"两条都钉成了断言，别靠自觉。
     查不到那份条件 ⇒ 什么都不做（不抛）：作者把键名写错的症状必须是"这一格没效果"，
     不是整场战斗断在一条声明上。 */
  runCustom(battle, hook, args, spec, who) {
    const builtin = this.BUILTIN_VERBS || [];
    const hits = [];
    for (const key of Object.keys(spec)) {
      if (builtin.indexOf(key) >= 0) continue;
      const d = battle.dex.conditions.get(key);
      if (!d || !d.exists || typeof d[hook] !== "function") continue;
      hits.push([typeof d.rocoFxOrder === "number" ? d.rocoFxOrder : 100, d, d[hook], key]);
    }
    /* 多个自定义效果挂一张表时，先后只由各自的 rocoFxOrder 定（同分按声明里的键序，
       那份顺序在 JSON 里是确定的）—— Node 台 FX3 拿 焚毁(10) / 食腐(20) 量的就是这条：
       先跑的那个把层数吃掉，后跑的那个就读到空槽。 */
    hits.sort((a, b) => a[0] - b[0]);
    for (const h of hits) {
      /* 作者的处理器长在 **dex 数据对象**上，不是引擎的 handler 代理（铁律 #33 同一条病）：
         所以 this 就是那份数据对象（`this.自己的辅助()` 可以调），
         而 add / boost / heal 这些引擎入口一律从递进去的 battle 上拿。 */
      h[2].apply(h[1], args.concat([spec[h[3]], who]));
    }
    return hits.length;
  },

  /* 换盘：词条 1033 的"传动"是整段旋转，甲方 2026-10-04 定的"杠杆置换"是**我方盘内两两对调**。
     两本账都要动 —— pokemon.js:1114 clearVolatile 会无条件拿 baseMoveSlots 复位技能格，
     只挪 moveSlots = 换一场人盘面又变回去（rocodrive 那份注释记的是同一条病）。
     聚能第 5 格不参与（rocoenergy.ensureJueneng 挂在尾巴上，不在洛克的"号位"讨论里）。 */
  swapSlots(pokemon, how) {
    const slots = pokemon && pokemon.moveSlots;
    if (!slots) return;
    const base = pokemon.baseMoveSlots;
    for (const arr of [slots, base]) {
      if (!arr) continue;
      const idxs = [];
      for (let i = 0; i < arr.length; i++) {
        if (arr[i] && arr[i].id !== "jueneng") idxs.push(i);
      }
      if (idxs.length < 2) continue;
      if (how === "pair") {
        for (let j = 0; j + 1 < idxs.length; j += 2) {
          const a = idxs[j], b = idxs[j + 1];
          const t = arr[a];
          arr[a] = arr[b];
          arr[b] = t;
        }
      } else {
        /* "rotate"：下标增加 + 回绕（和 rocodrive.rotate 同一个方向口径）。 */
        const m = idxs.length;
        const s = 1 % m;
        const old = idxs.map((i) => arr[i]);
        for (let j = 0; j < m; j++) arr[idxs[j]] = old[(j - s + m) % m];
      }
    }
  },

  /* 驱散（词条 3010 印记 / 1013 减益那一族的原语，#169 那 9 条载体一直等它）。
     分类只认 markKind：印记那一类守 1正1负，减益那一类各自共存（铁律 #37）——
     所以"驱散减益"和"驱散印记"是两套东西，spec.clear.kind 必须点名，不许一把全清。
     layers = 每枚最多摘掉几层（词条里有"每驱散 1 层…"的写法，也有整枚摘掉的写法）。
     ⚠ 返回值是**摘掉的总层数**，不是枚数 —— 百科那族句式的计价单位就是层
       （「每驱散1层，敌方获得5层灼烧」/「每层印记回复自己10%生命」），
       拿枚数当收益会让 3 层只给 1 档。这一格是 FX3 第一次真跑量出来的（焚毁 3 层只给了 2 段）。 */
  clearConditions(battle, spec, source, target, move) {
    const sides = spec.side === "self" ? [source.side]
      : spec.side === "both" ? [source.side, target && target.side]
        : (target && target.side ? [target.side] : []);
    let layers = 0;
    for (const s of sides) {
      if (!s) continue;
      for (const id in s.sideConditions) {
        const st = s.sideConditions[id];
        const cond = battle.dex.conditions.getByID(id);
        if (!cond || !cond.exists || !cond.markKind) continue;
        if (spec.kind && spec.kind !== "any" && cond.markKind !== spec.kind) continue;
        const want = typeof spec.layers === "number" ? spec.layers : 99;
        const have = st.stacks || 1;
        const took = have < want ? have : want;
        const left = have - took;
        layers += took;
        if (left > 0) {
          st.stacks = left;
          /* 改了层数就要重播那一条带值的行（Java 的 ShowdownLogParser 读第 4 段赋值），
             否则屏上角标还停在旧层数 —— 铁律 #22 那套"一行带值"的口径。 */
          battle.add("-sidestart", s, cond.name, left);
        } else {
          s.removeSideCondition(id);
        }
      }
    }
    return layers;
  },

  /* 底座不发 -sidestart、不上 chip 行（它没有 markPolarity，RocoScripts 那条现扫通道不登记它）——
     铁律 #22 那本账：一条增减行在 Cobblemon 那边固定停 2 秒。 */
}
