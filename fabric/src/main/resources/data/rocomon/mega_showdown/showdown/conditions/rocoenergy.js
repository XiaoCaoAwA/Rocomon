{
  name: "Roco Energy",
  /* 洛克能量（用户 2026-09-27 口径）：上场 10 / 上限 10；普攻 1、小技能 3、中技能 5、大招 8、回能技 4。
     能量不够的招式用引擎原生 onDisableMove 置灰（与挑衅同一套），只剩聚能能用；聚能下一回合 +5。
     能量存 pokemon.m：abilityState 会被 setAbility 重置，Mega/换特性会把能量回满。
     不发文字；每次变化发一条机器行 |-rocoenergy|p1a|能量|上限|待回复|招式:能耗,...
     由服务端在 Cobblemon 解释之前截下、剥掉，再同步给客户端。 */
  effectType: "SideCondition",

  ENERGY_MAX: 10,
  /* 能耗表（用户 2026-09-28 定的 B 方案）：威力基线 7 档 + 三条修正，夹在 1..8。
     以前是无差别三档（威力<70 一律 1 点），结果普攻几乎不要钱，满能量能平 A 十次。
     修正轴只挑 **Java 侧也算得出来**的那几个字段（power / accuracy / priority / effectChances），
     因为详情页不在战斗中、拿不到引擎那份结果，只能自己再算一遍（见 RocoCost.java）。
     两份必须逐值一致，守卫在沙盒 O 组。 */
  COST_MIN: 1,
  COST_MAX: 8,
  /* 威力上界:档位，从上往下第一个满足 p<=上界 的生效；超过最后一档就是 COST_MAX（>120 那档） */
  POWER_TIERS: [[35, 1], [55, 2], [70, 3], [85, 4], [100, 5], [120, 6]],
  /* 变化招：基线 2，带正先制的（守住 / 帮助这类）3 */
  COST_STATUS: 2,
  COST_STATUS_PRIORITY: 3,
  /* 一击必杀：dex 里就地裂/剪断/角钻/绝对零度四条，特征是「威力<=1 且命中<=30」。
     光看威力不行 —— 全 dex 有 61 条攻击招的 basePower<=1，其中 57 条是变威招
     （返 / 地球投 / counter / 环球 / 试练 / Z 招 ...），它们只是把威力写在运行时算。
     那 57 条走 COST_VARIABLE：Java 侧看不见 basePowerCallback，只能给个中位价，
     别自作主张按名字挑（名单两侧一定会漂）。 */
  COST_OHKO: 8,
  COST_VARIABLE: 3,
  VARIABLE_POWER: 1,
  OHKO_ACCURACY: 30,
  /* 命中低于这条 -1（必中和 100 不扣） */
  ACC_MIN: 90,
  ACC_PENALTY: 1,
  /* 附加效果概率到这条 +1。effectChances 两侧都是百分数（Cobblemon 的 Moves.class 读 JSON 的
     "chance" 时是 getAsDouble()，没除 100），别换成小数。 */
  SECONDARY_MIN: 30,
  SECONDARY_BONUS: 1,

  /* ==== 原生招那一侧的基价（甲方 2026-10-08《洛克玩法_隔离与能耗架构改造方案》#7）====
     口径是 §1 那一行：「洛克场次内原生招仍扣能量，但走独立 NativeMoveCost」，
     而 §4.3 明确否掉旧状 —— 旧写法是原生招直接落进上面那张洛克威力表，于是
     ① 洛克公式里那些隐含语义（变威给中位价、>120 给 8）会把没有这些语义的原生招估偏；
     ② 以后调洛克成本会**无意**改掉原生招（§8.4 要的是两份职责独立，
        「即使第一版结果碰巧相同」也不许共用一颗函数 —— NMC 组那条"顶掉 heuristicCost
        原生招一格都不动"量的就是这件事）。
     §4.5 只要求第一版「稳定、可解释、非零」，并明令本轮不重做平衡，所以这里是四条各对一句原文：
       基础 2（§4.5「普通攻击/变化类 → 基础能耗」，取 2 是与洛克侧变化招同档，
                 免得出现"原生变化招比洛克变化招还便宜"这种没出处的落差）
       威力三档 +1/+2/+3（§4.5「较高威力 → 基础 + 小幅威力档位修正」）
       范围 +1、强附加 +1（§4.5「多段 / 范围 / 强附加效果 → 基础 + 功能修正」）
       一击必杀 +1（§4.2 那句「原生招不能作为能量耗尽后的天然最优替代」——
                 一发必杀按基础价卖就正是那条逃生通道）
     ⚠「多段」这一档**故意没做**，不是漏：现读 `_probe/cb.jar` 的 `Move` 与 `MoveTemplate`
        只有 power / accuracy / priority / effectChances / target / pp / critRatio，
        **没有 multihit** ⇒ 写进 JS 就是"JS 会、Java 不会"的两本账（铁律 #2），
        要么以后两侧一起加（Java 得从别处取数），要么一直不做。
     ⚠ 上下限单开一份（NATIVE_MIN/MAX），与洛克那侧 COST_MIN/MAX 数字相同但**不是同一个常量**：
        以后抬洛克上限不许把原生招一起抬出去。 */
  NATIVE_BASE: 2,
  /* 从上往下第一个满足 p>=下界 的生效（与洛克那张"上界"表反着写，因为这里要的是"够不够高"） */
  NATIVE_POWER_STEPS: [[120, 3], [90, 2], [60, 1]],
  /* 影响不止一只的那批 target（全 dex 现扫的取值分布：all 29 / allAdjacentFoes 60 / allAdjacent 20 /
     allySide 14 / allies 4 / allyTeam 2 / foeSide 4 ⇒ 这七条都在 Cobblemon 那颗 `MoveTarget` 枚举里，
     Java 侧 `MoveTarget.Companion.fromShowdownId(串)` 落的同一个枚举名，两边比的是同一个词）。
     单体那批不算：normal / adjacentFoe / any / randomNormal / self / adjacentAlly /
     adjacentAllyOrSelf / scripted。 */
  NATIVE_MULTI_TARGET: ["all", "allAdjacent", "allAdjacentFoes", "allies", "allySide", "allyTeam", "foeSide"],
  NATIVE_CHANCE_MIN: 30,
  /* 与洛克侧同一**认法**（威力<=1 且命中<=30，因为 Java 没有 ohko 字段）、不同**常量** */
  NATIVE_OHKO_ACCURACY: 30,
  NATIVE_MIN: 1,
  NATIVE_MAX: 8,

  getEnergy(battle, pokemon) {
    if (pokemon.m.rocoEnergy === undefined) {
      pokemon.m.rocoEnergy = this.getMaxEnergy(battle, pokemon);
    }
    return pokemon.m.rocoEnergy;
  },

  getMaxEnergy(battle, pokemon) {
    if (pokemon.m.rocoEnergyMax === undefined) {
      pokemon.m.rocoEnergyMax = this.ENERGY_MAX;
    }
    return pokemon.m.rocoEnergyMax;
  },

  getPending(pokemon) {
    return pokemon.m.rocoPending || 0;
  },

  /* canOvercap 时可超过上限（多人宿舍一类特性用） */
  setEnergy(battle, pokemon, value, canOvercap) {
    const max = this.getMaxEnergy(battle, pokemon);
    const v = canOvercap ? Math.max(0, value) : Math.max(0, Math.min(max, value));
    pokemon.m.rocoEnergy = v;
    this.emit(battle, pokemon);
    return v;
  },

  addEnergy(battle, pokemon, delta, canOvercap) {
    return this.setEnergy(battle, pokemon, this.getEnergy(battle, pokemon) + delta, canOvercap);
  },

  addPending(battle, pokemon, delta) {
    pokemon.m.rocoPending = this.getPending(pokemon) + delta;
    this.emit(battle, pokemon);
  },

  flushPending(battle, pokemon) {
    if (!this.rocoOn(battle)) return;
    const pend = this.getPending(pokemon);
    if (pend <= 0) return;
    pokemon.m.rocoPending = 0;
    this.addEnergy(battle, pokemon, pend);
  },

  /* 只报在场的；用 PNX（p1a: 妙蛙花）当身份键，和服务端印记同步同一个口径。
     force：换人上场、每回合建 request 时必发，用来「重新认领这个槽位」；
     纯数值变化才去重，免得同一次行动刷出两条一样的行。 */
  emit(battle, pokemon, force) {
    if (!pokemon || !pokemon.isActive) return;
    const state = pokemon.side.sideConditions.rocoenergy;
    if (!state) return;
    const costs = pokemon.moveSlots
      .filter((s) => s && s.id)
      .map((s) => `${s.id}:${this.getMoveEnergyPayment(battle, pokemon, battle.dex.moves.get(s.id))}`)
      .join(",");
    const fields = [this.getEnergy(battle, pokemon), this.getMaxEnergy(battle, pokemon), this.getPending(pokemon), costs];
    const tag = `${pokemon.fullname}|${fields.join("|")}`;
    state.sent = state.sent || {};
    if (!force && state.sent[pokemon.fullname] === tag) return;
    state.sent[pokemon.fullname] = tag;
    battle.add("-rocoenergy", pokemon, ...fields);
  },

  /* 招式能耗的**唯一入口**（方案 §4.4 那颗 `getMoveEnergyCost`）。
     分流只管**基价**：湿润 / 沙暴 / 特性 / 奉献那些加减价吃的是同一场次的能量经济，
     两套招都要吃（方案 §10 原话「能量可以统一，但招式成本必须按归属分流」）；
     最后的夹子按归属各走各的上下限，这样改洛克那张表不会把原生招一起改掉。
     ⚠ 旧的 `moveCost` 这个名字**整条不留**（不留第二个名字同一件事）：所有调用点
        —— 两颗特性、dragonbitemark、emit、onDisableMove、onBeforeMove、台子、三份探针 ——
        必须一起翻，漏一处是 `is not a function`（响亮），只有 dragonbitemark 那颗带
        `cond.moveCost ? … : 3` 的三元会**静默退成 3**，所以沙盒有一条"全包不许再出现
        `.moveCost(`"的反向判据钉着。 */
  getMoveEnergyCost(battle, pokemon, move) {
    if (!move || move.id === "jueneng") return 0;
    const roco = this.isRocoMove(move);
    const base = roco ? this.rocoMoveCost(move) : this.nativeMoveCost(move);
    /* 奉献给过的层数会把"每被影响1次，能耗永久+1"那一档加到基价上（啃咬 skill_000632）。
       这本账记在 pokemon.m.fxRise 里（个体级、活得过换人），由 fengxianmark 在给层那一刻写；
       加在 applyCostMods **之前** ⇒ 湿润/沙暴/奉献-2 那些减价照样作用在已经涨上去的价上。
       表里没有那条招时它就是 0 ⇒ 原生招一律不受这本账影响（fxRise 只可能由洛克招写进去）。 */
    const rise = (pokemon && pokemon.m && pokemon.m.fxRise && pokemon.m.fxRise[move.id]) || 0;
    return this.applyCostMods(battle, pokemon, move, base + rise, roco);
  },

  /* 是不是洛克自己的招：**认数据不认名单** —— 与 Java 侧 `RocoScripts.readMove` 那三个键
     逐条同口径（`rocoEnergy` / `rocoDefend` / `rocoBattleSide`，见那颗方法里
     「三个键任一命中就算我们管的」那段注释）。作者自制的一条招只要写上任意一个就自动归
     洛克那一侧，不用等我们加名单（开放编辑那条红线）。
     ⚠ `rocoSkill`（百科词条号）**故意不算**：名册里那 8 份手工占位招没有它，
        认了就把它判成原生招、按原生那张表卖 = 屏上数字一夜变便宜。 */
  getMoveEnergyPayment(battle, pokemon, move) {
    const pending = pokemon && pokemon.volatiles && pokemon.volatiles.twoturnmove;
    if (move && pending && pending.move === move.id) return 0;
    return this.getMoveEnergyCost(battle, pokemon, move);
  },

  isRocoMove(move) {
    if (!move) return false;
    return typeof move.rocoEnergy === "number" || move.rocoDefend === true ||
      (typeof move.rocoBattleSide === "string" && move.rocoBattleSide.length > 0);
  },

  /* 洛克那一侧的基价：招式自己写的 rocoEnergy 优先，没写才按洛克那张威力表算。 */
  rocoMoveCost(move) {
    return typeof move.rocoEnergy === "number" ? move.rocoEnergy : this.heuristicCost(move);
  },

  /* 原生那一侧的基价（表与四条修正的出处都写在上面 NATIVE_* 那段注释里）。
     ⚠ 这一颗**不许**引用 `heuristicCost` / `POWER_TIERS` / `COST_*` —— 引用了就是没分流。
     变化招只吃「基础 + 范围」：`强附加` 与 `一击必杀` 概念上挂在会造成伤害的那一类上，
     而变化招数据里那个 chance 就是它的命中概率（拿它当附加效果会把 催眠术 之类算贵）。 */
  nativeMoveCost(move) {
    if (!move) return this.NATIVE_BASE;
    const status = move.category === "Status";
    const p = move.basePower || 0;
    let c = this.NATIVE_BASE;
    if (!status) {
      for (const s of this.NATIVE_POWER_STEPS) {
        if (p >= s[0]) { c += s[1]; break; }
      }
    }
    if (this.NATIVE_MULTI_TARGET.indexOf(move.target) >= 0) c += 1;
    if (!status && this.bestSecondaryChance(move) >= this.NATIVE_CHANCE_MIN) c += 1;
    if (!status && p <= 1 && this.moveAccuracy(move) <= this.NATIVE_OHKO_ACCURACY) c += 1;
    return this.clampNative(c);
  },

  /* 命中这一维两侧都要归一化一次：Showdown 的必中是布尔 true，Java 那边是 0/<=0。
     heuristicCost 与 nativeMoveCost 共用这一颗（同一个动作不留两份算式）。 */
  moveAccuracy(move) {
    if (move.accuracy === true) return 100;
    return typeof move.accuracy === "number" ? move.accuracy : 100;
  },

  /* 严格照 POWER_TIERS + 三条修正算，逐项都能被 RocoCost.java 独立复算（见上面那段注释）。
     变化招不看威力；一击必杀按「威力<=1 的攻击招」认，因为 Java 侧没有 ohko 字段。 */
  heuristicCost(move) {
    if (!move) return this.COST_STATUS;
    if ((move.id || "") === "jueneng") return 0;
    if (move.category === "Status") {
      return (move.priority || 0) > 0 ? this.COST_STATUS_PRIORITY : this.COST_STATUS;
    }
    const p = move.basePower || 0;
    if (p <= this.VARIABLE_POWER) {
      const acc = this.moveAccuracy(move);
      return acc <= this.OHKO_ACCURACY ? this.COST_OHKO : this.COST_VARIABLE;
    }
    let c = this.powerTier(p);
    if (move.accuracy !== true && typeof move.accuracy === "number" && move.accuracy < this.ACC_MIN) {
      c -= this.ACC_PENALTY;
    }
    if (this.bestSecondaryChance(move) >= this.SECONDARY_MIN) c += this.SECONDARY_BONUS;
    return this.clampCost(c);
  },

  powerTier(p) {
    for (const tier of this.POWER_TIERS) {
      if (p <= tier[0]) return tier[1];
    }
    return this.COST_MAX;
  },

  /* secondary 可以是单个对象也可以是数组；取最高那条的概率 */
  bestSecondaryChance(move) {
    const sec = move.secondary || move.secondaries;
    if (!sec) return 0;
    const list = Array.isArray(sec) ? sec : [sec];
    let best = 0;
    for (const s of list) {
      const chance = s && typeof s.chance === "number" ? s.chance : 0;
      if (chance > best) best = chance;
    }
    return best;
  },

  clampCost(c) {
    return Math.min(this.COST_MAX, Math.max(this.COST_MIN, c));
  },

  /* 原生那一侧自己的上下限（数字与上面相同，但是**两个常量** —— 以后抬洛克上限不许把原生招一起抬）*/
  clampNative(c) {
    return Math.min(this.NATIVE_MAX, Math.max(this.NATIVE_MIN, c));
  },

  /* 湿润印记：全技能能耗-1（百科）；夹回各自的下限，别让它变成免费招。
     沙暴（词条 3006）「地系技能能耗减半」：规则本身写在 rocosandstorm.js 里，这里只问一句
     「当前天气要不要改价」—— 方向是能量问天气，不是天气改能量，以后再加天气不用动这段。
     Java 侧那份 RocoCost 看不见天气（详情页不在战斗中），但战斗中技能格上的数字走的是
     emit() 里现算的那串，所以两边不会漂。
     ⚠ 最后一道夹子按**归属**各走各的上下限（`roco` 那一参就是从入口传下来的那个判定结果）：
        这一层是"同一场次的能量经济"，两套招都吃；上下限是两套账，不许共用一颗。
     ⚠ `c === 0` 那一支是**旧口径**（作者显式写 0 能耗的招就是免费，比如杠杆置换）：
        原生招的基价最低 2、减价最多 -1（湿润）-4（盲拧）也到不了 0…… 但盲拧那 -4 是对
        **任何**坐在 4 号位的招生效的，所以真能到 0。这一格是记忆里那条旧洞（任务 #64），
        本轮不收窄 —— 要收得连湿润那条一起定，别让分流看起来改了平衡。
     ⚠ 2026-10-16 §五 之后这一颗有**两把下限**：非奉献那一路还是 `clampCost`/`clampNative`
        （下限 1），奉献真的参与那一次才换下限 0 那一把。两把并存才是「只放奉献」。 */
  applyCostMods(battle, pokemon, move, cost, roco) {
    let c = cost;
    const wet = pokemon.side.sideConditions && pokemon.side.sideConditions.wetmark;
    if (wet) c -= 1;
    /* 特性给的加价（留学生 skill_000149「自己全技能能耗+2」/ 盲拧 skill_000085「4 号位的技能能耗-4」）。
       和上面天气那条同形：能量来问特性，不是特性去翻能量的账 ⇒ 以后再多一个来源不动这段。
       拿的是 pokemon.ability 那个 id 上的**数据对象**（现读：pokemon.ability 是字符串，
       dex.abilities.get(它).exists=true），所以不走事件代理 —— 铁律 #33 那条在这绕开了。
       键名故意不叫 modifyMoveCost：那是天气在用的名字，两边混一个就把"天气改价"和"特性加价"
       记成同一本账（天气对整个战场生效，特性只对带它的那只生效）。 */
    const ab = pokemon.ability && battle.dex.abilities.get(pokemon.ability);
    if (ab && ab.exists && ab.rocoModifyMoveCost) c = ab.rocoModifyMoveCost(battle, pokemon, move, c);
    /* 阵营侧条件里也有要改价的：奉献那一档「能耗-2」（词条 1009 / skill_000640 假寐那条句式）。
       和上面两条同一个方向 —— 能量问条件，不是条件翻能量的账 ⇒ 以后再多一枚改价印记不动这段。
       键名跟特性那一侧共用 rocoModifyMoveCost（都是"这一只/这一侧"那一档），天气那条另叫
       modifyMoveCost（全场那一档），两个名字就是两条账，别把它们并成一个。
       查的是 dex 里那份**数据对象**上的函数，不是 sideConditions 那个存储对象上的镜像 ——
       存储对象没有条件自己写的方法（铁律 #36 同一族），所以 state 自己从 pokemon.side 上取。 */
    const sc = pokemon.side.sideConditions;
    /* ⚠ 「这一支允不允许压到 0」按**这一次真动过数**判，不按"这招身上有没有奉献那几栏"判
       （甲方 2026-10-16 §五.4）。两条都在这：`c !== before` = 本次确实有阵营改价发生，
       `cond.rocoCostFloorZero === true` = 那一枚自己声明它这一档允许落到 0。
       ⇒ 没点数 / 不是 `rocoFengxianUser` 的招，`rocoModifyMoveCost` 原样交回 cost，两处都不满足，
         下限照旧是那把老夹子（`COST_MIN` / `NATIVE_MIN` 仍是 1，§五.3 明令不许为了奉献把全局改成 0）。
       ⚠ 这一格只决定**用哪把下限**，不改任何系数：-2 那一颗住在 `fengxianmark.fxCoef.cost`，
         这里不许出现第二个数（§五.5）。 */
    let freeFloor = false;
    if (sc) {
      for (const id in sc) {
        const cond = battle.dex.conditions.getByID(id);
        if (cond && cond.exists && cond.rocoModifyMoveCost) {
          const before = c;
          c = cond.rocoModifyMoveCost(battle, pokemon, move, c);
          if (c !== before && cond.rocoCostFloorZero === true) freeFloor = true;
        }
      }
    }
    const weather = battle.field.getWeather();
    if (weather && weather.modifyMoveCost) c = weather.modifyMoveCost(battle, pokemon, move, c);
    /* 奉献参与那一支：下限 0、**上限照旧按归属各走各的**（与旧口径同一分流，不是新造一颗夹子）。
       非奉献那一路一个字不改：`c === 0` 那支旧洞（任务 #64，本轮明令不收窄）+ 各自 clamp 照跑。 */
    if (freeFloor) return Math.min(roco ? this.COST_MAX : this.NATIVE_MAX, Math.max(0, c));
    return c === 0 ? 0 : (roco ? this.clampCost(c) : this.clampNative(c));
  },

  /* 总闸读的是**引擎 realm 的一个全局**，不是启动时的快照：Java 每场战斗往战斗流里写一行
     `>eval globalThis.__gbRocoOn=<true|false>` 就够了。通道两端各自核过（不是照名字推的）：
     Java 侧 `PokemonBattle.writeShowdownAction(String...)`（public final，同一个类的 stop()
     本来就在写 `>forcetie`）→ JS 侧 `sim/battle-stream.js:80` 只吃 `>` 开头的行 →
     `:172 case "eval"` → `:207 eval(message)`。
     ⚠ 默认值必须站在「开着」那一侧：这行没送到 = 桥断了，此时**照旧全开**才是安全的 ——
     反过来默认关会让整套洛克玩法在 Java 那一次没执行时静默消失（最难查的那种失效）。
     ⚠ 必须带 `globalThis.` 前缀：eval 跑在 battle-stream 那个模块作用域里，裸 let/var 不跨模块。 */
  rocoOn(battle) {
    const current = battle || globalThis.__gbRocoBattle;
    if (current && typeof current.__gbRocoEnabled === "boolean") return current.__gbRocoEnabled;
    return false;
  },

  /* 「这只宠走不走洛克套」—— 甲方 2026-10-04 的口径：「宝可梦系统下野生精灵还是会使用聚能，
     只能在洛克系统下使用」。JS 读不到 Java 那颗 `MonRules`（它按**物种命名空间**判，而 Showdown
     这边的 dex 键是裸 toID 名，命名空间在这条路上看不见），所以用一条 JS 自己算得出的等价判据：
     **系别里有 roco\* 就是洛克宠**。名册 61 只的 primaryType 全是 roco 开头（沙盒现扫产物 species
     JSON 钉住这条），原生那些系没有一个以 roco 开头（`rock` 只差一个字母，所以要求长度 > 4 且
     前缀之后还有内容 —— 见下面那条 `id.length > 4` 不是随手写的）。
     ⚠ 键形两种都要认：真机 `getTypes()` 交出来的是 `RocoIce` 还是 `rocoice` 没在屏上量过，
     而 0.4.88 那条「攻方键逐字比、归一化会盖住真缺陷」的教训就摆在这 ⇒ 归一化只用来**放宽识别**、
     不用来比对。
     ⚠ 认错的后果是安全的：少一格聚能 + 按原生 PP 打，**不会**出现"扣能量又没法聚能"的卡死，
     因为扣费用的是同一个谓词（不认就整条不参与）。 */
  rocoMon(pokemon) {
    if (!pokemon || typeof pokemon.getTypes !== "function") return false;
    return pokemon.getTypes().some((t) => {
      const id = String(t).toLowerCase().replace(/[^a-z0-9]/g, "");
      return id.length > 4 && id.slice(0, 4) === "roco";
    });
  },

  /* 闸 + 归属两问一起过：这一只此刻该不该走洛克那套。 */
  rocoFor(pokemon) {
    return this.rocoOn() && this.rocoMon(pokemon);
  },

  /* 两份**世界环境**（甲方 2026-10-13「开始写把这两个特性落实」= 秋收的「草系环境」与
     安眠的「王国入夜」）。JS 读不到世界（`GraalShowdownService.createContext` 是
     `HostAccess.EXPLICIT` 且没调 `allowHostClassLookup` ⇒ `Java.type` 走不通，0.4.120 量过），
     所以由 `RocoGateSync` 每场战斗推两行 `>eval globalThis.__gbRocoNight=…` / `…Grass=…`。
     ⚠ 这两颗的默认值**故意站「不是」那一侧**，与上面 `rocoOn()` 相反：桥断的时候"照旧开"是
     安全（关掉整套玩法等于删玩家的宠），而环境那一格"照旧不开"才是安全 —— 它只会少给一次
     收益，不会凭空多给。那条"别把没跑到的东西说成生效"的红线反过来也成立。
     ⚠ 特性只许问这两颗函数，不许各自去读那个全局（同一件事留两份判定必漂，铁律 #38）。 */
  rocoNight() {
    const b = globalThis.__gbRocoBattle;
    return !!b && b.__gbRocoNight === true;
  },

  rocoGrass() {
    const b = globalThis.__gbRocoBattle;
    return !!b && b.__gbRocoGrass === true;
  },

  /* 聚能：洛克那条第 5 格。闸=关、或这只宠走的是宝可套 ⇒ 一格都不补
     （真机 21:23:55 `|move|p2a: …|Jueneng|p2a`，野生铁甲蛹自己用了聚能 = 撞红线）。 */
  ensureJueneng(battle, pokemon) {
    if (!pokemon || !pokemon.moveSlots) return;
    if (!this.rocoFor(pokemon)) return;
    if (pokemon.moveSlots.some((s) => s && s.id === "jueneng")) return;
    const slot = () => ({
      move: "Jueneng", id: "jueneng", pp: 9999, maxpp: 9999, target: "self",
      disabled: false, disabledSource: "", used: false,
    });
    pokemon.moveSlots.push(slot());
    if (pokemon.baseMoveSlots && !pokemon.baseMoveSlots.some((s) => s && s.id === "jueneng")) {
      pokemon.baseMoveSlots.push(slot());
    }
  },

  /* 把引擎漏挂的那次 assign 补回来。
   * scripts/pokemon.js 里的 getCappedBoost / getStat / calculateStat / ignoringItem 只有挂到
   * **实例**上才算数，而引擎只在 Pokemon 构造里挂一次（sim/pokemon.js:93 读
   * battle.format.pokemon || battle.dex.data.Scripts.pokemon）。真机上 MSD 的
   * receiveScriptData 比这一步晚：数据进了 dex.data.Scripts.pokemon，实例却已经建好了，
   * 于是段位照样被 sim/pokemon.js:847 的 ±6 夹住（实测签名 [def][6] 之后不再动）。
   * 这里不重写任何逻辑，数据源就是引擎自己那份 Scripts.pokemon；三个活缝都会调它，
   * 所以用 __gbScripts 记一次，重复调用只是把同一批函数再指回去。 */
  applyScripts(battle, pokemon) {
    if (!pokemon || pokemon.__gbScripts) return;
    const s = battle && battle.dex && battle.dex.data && battle.dex.data.Scripts;
    if (!s || !s.pokemon) return;
    pokemon.__gbScripts = true;
    Object.assign(pokemon, s.pokemon);
  },

  patchRandomizer(battle) {
    /* 伤害随机数跟总闸（甲方 2026-10-06：「洛系统的伤害随机数在 cobblemon 中禁用，洛克系统就恢复」）。
       那一档长在引擎自己身上（现读 `sim/battle.js:1962`）：
         randomizer(baseDamage) { const tr = this.trunc; return tr(tr(baseDamage * (100 - this.random(16))) / 100); }
       ⇒ 每一发落在 85%~100%（random(16) = 0..15）。两个调用点：`battle-actions.js:2226`（正常伤害）
       与 `:2335`（混乱自伤），都走 `this.battle.randomizer(...)` ⇒ 接收者就是 Battle 实例。
       ⚠ 不改引擎文件：MSD 每次升级会把 `<gameDir>/showdown/` 整份重解（`CobblemonConfig.autoUpdateShowdown`
         那条 `deleteRecursively` + `unzipFile`），手改的 JS 下一次升级就没了 ⇒ 在**实例**上补放一层覆盖，
         形状与 applyScripts 同一类。
       ⚠ 关着那一档取的是引擎自己 r=0 的结果（区间上界、不打折），不是我再算一个平均数。
       ⚠ 判定只有一座桥：问 `rocoOn()`（0.4.120 的唯一出处，铁律 #38）—— 这里不许出现第二份读 globalThis 的。 */
    if (!battle || battle.__gbRandomizer) return;
    const orig = battle.randomizer;
    if (typeof orig !== "function") return;
    const en = this;
    battle.__gbRandomizer = true;
    battle.randomizer = function (baseDamage) {
      if (en.rocoOn()) return orig.call(this, baseDamage);
      return orig.call(this, baseDamage);
    };
  },

  installBothSides(battle, source) {
    this.patchRandomizer(battle);
    for (const side of battle.sides) {
      if (!side || side.sideConditions.rocoenergy) continue;
      side.addSideCondition("rocoenergy", source);
    }
    for (const side of battle.sides) {
      if (!side) continue;
      for (const p of side.pokemon) {
        this.applyScripts(battle, p);
        this.ensureJueneng(battle, p);
        this.getEnergy(battle, p);
      }
      /* 清扫排在上面那圈之后：`side.active` 是当场那一只，此时底座已经挂上、闸的值也已经推到位 */
      for (const side of battle.sides) {
        if (!side || !side.active) continue;
        for (const p of side.active) this.takeOverStatus(battle, p);
      }
    }
  },

  onSideStart(side) {
    /* 不发 -sidestart：这是系统底座，不是玩家看得见的印记 */
    const battle = side.battle;
    for (const p of side.pokemon) {
      this.effect.applyScripts(battle, p);
      this.effect.ensureJueneng(battle, p);
      this.effect.getEnergy(battle, p);
    }
  },

  onSwitchIn(pokemon) {
    const battle = pokemon.battle;
    this.effect.takeOverStatus(battle, pokemon);
    this.effect.applyScripts(battle, pokemon);
    this.effect.ensureJueneng(battle, pokemon);
    this.effect.emit(battle, pokemon, true);
  },

  /* ---------- #4 状态双轨：原生异常 → 洛克印记（「哪一枚」由声明表说，不在这里写名单） ----------
     甲方 2026-09-30 定了那五条「做成印记行的一层，不占槽」（灼伤 brn 当时就没收，原话记在这儿：
     只点了中毒/麻痹/睡眠/冻结，别顺手改没在口径里的东西）；
     甲方 2026-10-08 补的是**正向口径**：「slp/par 在洛克场次里要产生洛克结果。不要依赖
     statusTakeover 的副作用…新增/落地一份独立的、显式的洛克状态→印记声明表（数据）」。
     ⇒ 于是「哪条原生异常给哪枚印记」整条搬进 `rocomarkgrant`（真源
     `packbuild/roco_status_marks.json` → 生成器），这里只留**问法**：
       · 表里有行 ⇒ ① 原生异常不许进 Cobblemon 的异常槽（`return false` = 方案 §5.3 那一问
         只管这件事：「允不允许进原生异常系统」）②**同一时刻**落下表里那枚印记
         = 洛克规则自己给的结果，不是「先让原生失败，再偷偷补一枚」；
       · 表里没行 ⇒ 原生照旧、那颗胶囊照旧画（所以屏上不会出现「拦了却什么都没发生」的空洞）。
     ⚠ 旧的 `statusTakeover` 那份名单**整条退役、一个字都不留**（铁律 #38：同一件事留两本账
     迟早会漂；与 0.4.167 那条布尔键 `rocoNeedsRocoSystem` 同一处理）。
     ⚠ 灼伤(brn) 今天表里没有行 ⇒ 洛克场次里它照旧走原生那颗胶囊，**这一格既没收窄也没放宽**；
     要收它 = 先在 JSON 里加一行重跑生成器，不是在这里补。
     ⚠ 为什么「落印记」必须写在**否决这一颗处理器里**，而不是再挂一颗底座去听同一个事件：
     `sim/battle.js:665-690` 实测 handler 返回 false ⇒ `relayVar = false` ⇒ 循环 break，
     两颗侧条件抢 `SetStatus` 只有**先跑的那颗**有机会（顺序由 `speedSort` 定）⇒
     「第二颗底座负责补」会静默收不到事件，那才是方案文档要避免的那个空洞。
     ⚠ 层数与免疫**不在这里说**：递过去的 sourceEffect 不带 `rocoMarkStacks`，走各枚印记自己的
     `markStackTotal`（`rocoMarkStacks || markTakeoverStacks || 1`）与 `markImmuneType(s)`
     ⇒ 与改造前**逐字同一个形状**（这次是搬家，不改行为）。
     ⚠ 代价照旧（0.4.178 之前就在）：纯变化系招式（如电磁波）在引擎看来「上状态失败」，
     会播一条 But it failed! 而印记其实已经刻上了 —— 那是 `hitAction` 的既有分支，
     本轮没有一起动它（要改的是返回值形，`sim/battle-actions.js:2017-2021` 那三档语义）。
     ⚠ 这一整格从 0.4.129 起跟着闸走：闸=关 ⇒ 第一行就把这一支整个拦下，一个 `return false`
     都不许有、一枚印记也不许补（异常槽被改道掏空 = 屏上那颗胶囊也没了，那两条投诉同一根因）。 */
  statusMark(battle, statusId) {
    /* 唯一的一问：闸=开 + 表里有行 ⇒ 交回那枚印记 id；否则 null（= 这一条不归洛克规则管）。
       表读不到（条件没装上 / 那颗没有 markFor）也交回 null ⇒ 原生照旧，不静默改道。 */
    if (!this.rocoOn() || !statusId || !battle) return null;
    const GR = battle.dex.conditions.get("rocomarkgrant");
    if (!GR || !GR.exists || typeof GR.markFor !== "function") return null;
    return GR.markFor(statusId);
  },
  /* 进场清扫（甲方 2026-10-07「启动洛克系统的时候关闭cobblmon系统的负面改用洛克的，
     这样不会出现效果bug」）。`onSetStatus` 那道改道只管**被上的那一刻**，而 Cobblemon 的
     异常状态是**存在个体上、跨场带着走的** ⇒ 上一场睡着的宠下一场照样带进洛克玩法，
     改道那条一次都不会被叫到（真机 22:45 的 `chip 行 side=p2 … 状态=slp … 能量条=10/10`
     就是这个形状：同一秒 `总闸=true`）。这里补一遍"进场时已经带着"的那一半。
     ⚠ 只扫**在场上的那一只**，不扫板凳：印记是阵营状态（按格子存），扫全队会把
     六只的异常全换成坐在格子上的印记。 */
  takeOverStatus(battle, pokemon) {
    const mark = this.statusMark(battle, pokemon && pokemon.status);
    if (!mark) return;
    pokemon.clearStatus();
    pokemon.side.addSideCondition(mark, pokemon, this);
  },
  onSetStatus(status, target, source, sourceEffect) {
    /* 闸=关 ⇒ 原生那一格原样交回（异常栏跟着自己回来，不用改渲染）。铁律 #3：只用块注释。 */
    const mark = this.effect.statusMark(target.battle, status && status.id);
    if (!mark) return;
    target.side.addSideCondition(mark, source || target, this.effect);
    return false;
  },

  /* 回合开始前引擎重算可用招式：能量不够的直接灰掉，玩家点不了、AI 也不会选 */
  onDisableMove(pokemon) {
    /* 闸=关 ⇒ 一格都不许置灰（这一颗原来没问过闸：能耗上限 8，而"留学生"那类 +2 加价
       能把一条招顶到 10 以上 ⇒ 关着洛克玩法时也会白灰一格。甲方 2026-10-07
       「都设置好类似技能池那种隔离」= 每一处洛克的账都要能被那颗闸整条摘掉）。 */
    if (!this.effect.rocoOn()) return;
    const battle = pokemon.battle;
    const have = this.effect.getEnergy(battle, pokemon);
    for (const slot of pokemon.moveSlots) {
      if (!slot || slot.id === "jueneng") continue;
      if (this.effect.getMoveEnergyPayment(battle, pokemon, battle.dex.moves.get(slot.id)) > have) {
        pokemon.disableMove(slot.id, false, this.effect);
      }
    }
  },

  /* 真正扣能量的地方。置灰之后这里的拦截只是保险（回合中途被压制掉能量时才会走到） */
  onBeforeMovePriority: 1,
  onBeforeMove(pokemon, target, move) {
    if (!move) return;
    const battle = pokemon.battle;
    if (!this.effect.rocoOn(battle) && (move.id === "jueneng" || move.rocoBattleSide === "roco")) return false;
    this.effect.installBothSides(battle, pokemon);
    /* 闸=关 ⇒ 不回填 PP、不扣能量、不拦出手。闸=开 ⇒ **这一场所有人都按能量付**，
       与这只宠是什么系别无关（甲方 2026-10-07「能量系统使用技能不会消耗能量…都设置好类似
       技能池那种隔离」）。
       ⚠ 这一支从 `rocoFor(pokemon)` 翻回 `rocoOn()` 的账：0.4.121 那版把三件事一起绑到了
       "这只是不是洛克宠"上，可那句红线管的是**第 5 格那一招「聚能」该不该给**（原生野生宠
       自己使出了聚能 = 洛克招泄漏），不是"这场战斗用哪套计费"。两根轴混成一根的后果是真机
       22:45 那一局：`归套扫描 参战宠=2 走洛克套=0 … 总闸=true` ⇒ 屏上画着能耗石、
       引擎一格都不扣。聚能那一格仍然走 `rocoFor`（在 ensureJueneng 里，一个字没动）。
       ⚠ `installBothSides` 留在闸**之前**是故意的：那颗还要挂 `applyScripts`
       （段位 ±99 与线性 getStat 那套修伤类覆盖，0.4.113 明确不跟着关）。 */
    if (!this.effect.rocoOn()) return;
    this.effect.refillPP(pokemon);
    this.effect.flushPending(battle, pokemon);
    if (move.id === "jueneng") return;
    const cost = this.effect.getMoveEnergyPayment(battle, pokemon, move);
    const have = this.effect.getEnergy(battle, pokemon);
    if (have < cost) return false;
    this.effect.setEnergy(battle, pokemon, have - cost);
  },

  /* PP 已取消（用户 2026-09-27）：用完立刻补满，免得引擎用「PP 耗尽」拦住出手。
     ⚠ 闸=关时这一句**必须不跑** —— 甲方 2026-10-04 那句「使用技能不消耗 pp」量的就是它：
     Java 那颗 `MovePpAlwaysFullMixin` 已经问过闸了，可真正让 PP 永远满的是这里，而它在 JS 里。 */
  refillPP(pokemon) {
    /* 跟着**系统**不跟着归属：理由与上面 `onBeforeMove` 那一条同一次翻案。 */
    if (!this.rocoOn()) return;
    for (const list of [pokemon.moveSlots, pokemon.baseMoveSlots]) {
      if (!list) continue;
      for (const s of list) {
        if (s && typeof s.maxpp === "number") s.pp = s.maxpp;
      }
    }
  },

  onAfterMove(pokemon) {
    this.effect.refillPP(pokemon);
  },

  /* 回合结束把聚能欠账打上，下一回合开局就能用 */
  onSideResidualOrder: 20,
  onSideResidual(side) {
    const battle = side.battle;
    for (const p of side.active) {
      if (p && p.hp) this.effect.flushPending(battle, p);
    }
  },
}
