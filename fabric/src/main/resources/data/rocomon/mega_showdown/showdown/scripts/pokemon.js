{
  /* 洛克能量的安装点：MSD datapack scripts 入口，文件名 pokemon → Scripts.pokemon，
     引擎在每只精灵的构造函数里 Object.assign 到实例上（sim/pokemon.js 第 93 行）。
     招式 request 生成之前补聚能格、给双方装 rocoenergy，并把在场精灵的能量/能耗同步出去；
     所以第一回合的 request 里就有聚能。

     rococritzero 走同一个入口：洛克没有暴击，暴击率必须在**第一次出手之前**就是 0，
     晚一回合装就等于放首发挨一发会心。 */
  getMoveRequestData() {
    const battle = this.battle;
    const gate = battle.dex.conditions.get("rocosystemgate");
    if (gate.exists) gate.install(battle);
    const cond = battle.dex.conditions.get("rocoenergy");
    if (cond.exists && cond.installBothSides) {
      cond.installBothSides(battle, this);
    }
    const crit = battle.dex.conditions.get("rococritzero");
    if (crit.exists && crit.installBothSides) crit.installBothSides(battle, this);
    /* 天气底座（rocoweather）：同一套「系统底座」装法。它只在引擎那把 SetWeather 闸上
       否掉 MSD 内置那七条原生天气，玩家看不见它 —— 晚装一回合，首发那一下求雨/日照照样起效。 */
    const wx = battle.dex.conditions.get("rocoweather");
    if (wx.exists && wx.installBothSides) wx.installBothSides(battle, this);
    /* 应对底座（rococounter）：同上，也是系统底座。它自己不出效果，效果长在防御招的
       onModifyPriority / onHit 上，但判定要读对面的 side.choice.actions，所以两边都得挂。 */
    const ct = battle.dex.conditions.get("rococounter");
    if (ct.exists && ct.installBothSides) ct.installBothSides(battle, this);
    /* 增益底座（rocogain）：吸血/连击数的账本与两条引擎缝，同上也是系统底座。
       它自己不发任何行，效果长在 onAfterMoveSecondarySelf / onModifyMove 上。 */
    const gn = battle.dex.conditions.get("rocogain");
    if (gn.exists && gn.installBothSides) gn.installBothSides(battle, this);
    /* 克制底座（rocochart，#155）：洛克的双倍克制封顶 3×。引擎把双系按指数相加乘成 4×，
       而 3× 在数据侧写不出来（typeMod 只能是整数），只能在伤害算完之后缩 —— 所以它是一条
       onFoeModifyDamage，装在两侧。晚装一回合的代价就是那一发按 4× 算，和另外五枚底座同一时机。 */
    const tc = battle.dex.conditions.get("rocochart");
    if (tc.exists && tc.installBothSides) tc.installBothSides(battle, this);
    /* 命中底座（rocohitcap，甲方 2026-10-09「直接隐藏提升或者降低躲避率和命中率的技能和特性」）：
       第十一条同一条路。它挡的是 sim/battle-actions.js:882 那条 runEvent("ModifyAccuracy") ——
       特性（雪幕/沙隐/纠缠之足/奇异皮肤/复合眼/毅力/幸运之足…）与场地（重力）那一族**乘命中率**的账，
       段位那一族长在 getCappedBoost（这同一份文件里，见下面那颗）。
       晚装一回合 = 首发那一发按被乘过的命中率掷 ⇒ 和另外十枚底座同一时机、同一理由。 */
    const hc = battle.dex.conditions.get("rocohitcap");
    if (hc.exists && hc.installBothSides) hc.installBothSides(battle, this);
    /* 搬运底座（rocomarkfollow）：印记「跟随个体」那条通道（甲方 2026-10-02 定双轨）。
       它必须在**第一次换人之前**就在两侧，否则首发挨的那几层印记会在第一次下场时留在槽位上
       被对面下一只继承 —— 正是甲方报的那个 bug。 */
    const mf = battle.dex.conditions.get("rocomarkfollow");
    if (mf.exists && mf.installBothSides) mf.installBothSides(battle, this);
    /* 传动底座（rocodrive，#24 / 词条 1033，甲方 2026-10-03 定的"回合开始位移、线性回绕、留着"）：
       同样第八枚系统底座。效果长在自己的 onBeforeTurn 上（battle.js:727 把 "BeforeTurn" 放在
       **不加前后缀**的白名单里 ⇒ 侧条件挂上就会被 eachEvent 挨只调到）；回合 1 的 BeforeTurn
       早于这里装底座，那"首次位移"就是回合 2 起手 —— 读得通词条那句「回合开始时」。 */
    const rv = battle.dex.conditions.get("rocodrive");
    if (rv.exists && rv.installBothSides) rv.installBothSides(battle, this);
    /* 原生盘底座（roconative，甲方 2026-10-05「在 cobblemon 战斗系统中那些洛克精灵的特性和技能
       先按照文档给的来写」）：闸=**关**的时候才动手，把这只洛克宠的出招盘换成《全部招式池》里
       ≤ 当前等级的招；闸=开的时候它自己第一句就返回，那 4 格照旧是洛克招 —— 所以这一步挂在
       这里对已发出去的四张指令单（#165/#166/#178/#179）零影响。
       必须在 return 之前：引擎的 getMoveRequestData 是拿 this.moveSlots 现拼 request 的
       （sim/pokemon.js:283），晚一步这一回合就还是旧盘。 */
    const nv = battle.dex.conditions.get("roconative");
    if (nv.exists && nv.applyDisk) nv.applyDisk(battle, this);
    /* ⚠ 推能量表必须排在**上面所有改写技能盘的那一步之后**（换盘 / 混合盘 / 钉盘 / 传动旋转 /
       杠杆置换都会动 `moveSlots`）。真机 2026-10-09 19:22 那一局取证到的形状：客户端
       `技能格能耗 招式=zhexianchongji … 能耗=-1 … 表里=jueneng,shanguangchongji,flamecharge,
       maichongguangxian,toushe` —— 表里那五条是**玩家刚换上来的那五条**，而屏上四格是钉盘之后的
       折线冲击/虹光冲击/光刃/天光 ⇒ **四条全查不到 ⇒ 满屏 `15/15`**；同局 19:25:59 那条
       `能量表签名没变，这一包不发 … [zhexianchongji, hongguangchongji, guangren, tianguang, jueneng]`
       说明服务端后来算对了却不再重发（签名去重）。旧写法把 emit 放在最前面（第 14 行），
       推的就是"改写之前"那份盘的账。
       `installBothSides` 留在最前面（那是装底座/补丁函数，晚装一回合会让首发那一下按旧规则走）。 */
    if (cond.exists && cond.emit) cond.emit(battle, this, true);
    if (cond.exists && cond.rocoOn(battle)) cond.refillPP(this);
    else {
      this.moveSlots = this.moveSlots.filter(s => s && s.id !== "jueneng");
      this.baseMoveSlots = this.baseMoveSlots.filter(s => s && s.id !== "jueneng");
    }
    return Object.getPrototypeOf(this).getMoveRequestData.call(this);
  },

  /* 携带道具的被动效果全部归零（洛克没有"携带道具"这个概念，用户 2026-09-29 定）。
     钉的是引擎自己那把开关，不是去删道具数据：sim/battle.js 的 runEvent / singleEvent 两处都写着
        if (effect.effectType === "Item" && target.ignoringItem()) 跳过该处理器
     所以这里返回 true，剩饭/讲究头带/树果这一整类 Item 效果就一处都不再触发；
     pokemon.js 里 canUseItem() 是 return !this.ignoringItem()，顺带把引擎侧的"能用道具"也关掉；
     伤害计算那行取的是 this.ignoringItem() ? "" : this.item，等于按"没带东西"算。
     引擎留了三个例外事件（Start / SwitchIn / TakeItem）不看这把开关，那是 knockout 与
     开局播报那条链，不影响"这一回合道具生不生效"。
     背包里那格能不能点，是 Cobblemon 侧的事，由 BattleBagItemBanMixin 管。 */
  ignoringItem() {
    const energy = this.battle.dex.conditions.get("rocoenergy");
    if (energy.exists && energy.rocoOn(this.battle)) return true;
    return Object.getPrototypeOf(this).ignoringItem.call(this);
  },

  /* 洛克的能力等级：一层 ±10%，能叠到 99 层（用户 2026-09-29 定，不是宝可梦那套 ±6 阶梯）。
     引擎里挡在路上的只有两处，都在 sim/pokemon.js：
       :854  getCappedBoost 把段位夹在 ±6 —— battle.boost 的唯一闸门（boostBy 调的是 this 上的它，
             所以只覆盖这一个，boostBy 不用碰）
       :317/:348  calculateStat 与 getStat 查 [1,1.5,2,2.5,3,3.5,4] 那张阶梯表，并且 >6 也按 6 算
     倍率一律整数量化 floor(基础 × (10+段位) / 10)，不用浮点乘：5 × (1-0.8) 在浮点下是
     0.9999…，floor 会白偷一层。
     负方向夹在 ×0.1（-9 层）：线性外推到 -10 层就是 0，防御 0 会让伤害公式除零、速度 0 会让
     出手顺序退化。段位本身照样能叠到 ±99，只是不再往下换算。
     基础值仍由引擎自己算（wonderroom 换位、alphaBoosts、Modify* 特性事件都留在原路里），
     这里只把「段位 → 倍率」这一段换成洛克的口径。
     范围这一格在 2026-10-09 翻了案（甲方「能不能在洛克战斗系统中直接隐藏提升或者降低躲避率和
     命中率的技能和特性」+ 本轮指令「优先采用仅在洛克玩法开启时生效的规则层处理」）：
     旧那句「命中/闪避不在里面，那些键原样交回引擎的 ±6 夹子，别替它们做决定」**作废** ——
     现在闸=开时这两枚键**根本不许落地**。
  ⚠ 摘键而不是夹成 0：sim/battle.js:1600 之后是 `for (boostName in boost)`（:1605），
     看不到键就一条 -boost/-unboost 都不发 ⇒ 屏上、战斗文字、日志一起"隐藏"（他要的那个词）；
     留着键写 0 会走 :1650 那句 `this.add(msg, target, boostName, 0)` ⇒ 屏幕上多一句"什么也没发生"。
     顺带白捡的空转（现读那几条的体，都不用再写第二份判定）：keeneye / illuminate / mindseye 自己
     那句 `delete boost.accuracy` 与 `move.ignoreEvasion = true`、unaware 的 `boosts["evasion"] = 0`、
     moody 那两格跳过、supersweetsyrup 的 `boost({evasion: -1})` —— 段位永远 0，它们就都没得改。
     第二条来路（特性/场地直接乘命中率那一族）不归这里，长在 rocohitcap 那颗底座上（同一颗闸）。
  ⚠ 这一整段是**洛克规则**，跟着「洛克王国对战系统」那颗总闸走（用户 2026-10-05「降低或者增加
     物攻，物防，速度，特攻，特防的变化类招式在cobblemon系统中有没有恢复原生的」—— 当时答案是
     **没有**：这三处从 0.4.x 起一个字都没问过闸，关着玩法时原生对局照样能叠到 ±99）。
     闸的口径只有一份：问 rocoenergy 那座桥的 rocoOn()（0.4.120 的唯一出处，铁律 #38），
     这里不去读那个全局本身、不写第二份判定。桥断了（条件没装上 / 那颗函数不在）照旧站在洛克那一侧，
     与那座桥自己的默认值同方向 —— 宁可按已发的口径跑，不要静默退回另一套算法。 */
  getCappedBoost(boosts) {
    const en = this.battle && this.battle.dex && this.battle.dex.conditions.get("rocoenergy");
    if (!en || typeof en.rocoOn !== "function" || en.rocoOn(this.battle)) {
      delete boosts.accuracy;
      delete boosts.evasion;
      const capped = {};
      const rest = {};
      for (const name in boosts) {
        const b = boosts[name];
        if (!b) continue;
        if (name !== "atk" && name !== "def" && name !== "spa" && name !== "spd" && name !== "spe") {
          rest[name] = b;
          continue;
        }
        const cur = this.boosts[name] || 0;
        capped[name] = Math.max(-99, Math.min(99, cur + b)) - cur;
      }
      const orig = Object.getPrototypeOf(this).getCappedBoost.call(this, rest);
      for (const name in orig) capped[name] = orig[name];
      return capped;
    }
    /* 闸=关 ⇒ 整段交回引擎自己那颗（±6 夹子），一项都不许被我们放宽 */
    return Object.getPrototypeOf(this).getCappedBoost.call(this, boosts);
  },

  getStat(statName, unboosted, unmodified) {
    const en = this.battle && this.battle.dex && this.battle.dex.conditions.get("rocoenergy");
    if (!en || typeof en.rocoOn !== "function" || en.rocoOn(this.battle)) {
      const base = Object.getPrototypeOf(this).getStat.call(this, statName, true, unmodified);
      if (unboosted) return base;
      const stage = this.boosts[String(statName).toLowerCase()] || 0;
      return Math.floor((base * Math.max(1, Math.min(109, 10 + stage))) / 10);
    }
    return Object.getPrototypeOf(this).getStat.call(this, statName, unboosted, unmodified);
  },

  /* 伤害公式走的是这条（sim/battle-actions.js:2161 直接传 boosts[stat] 进来），
     和 getStat 必须是同一个倍率，否则面板与实伤不一致 —— 跟着闸也是同一颗闸、同一个方向。 */
  calculateStat(statName, boost, modifier, statUser) {
    const en = this.battle && this.battle.dex && this.battle.dex.conditions.get("rocoenergy");
    if (!en || typeof en.rocoOn !== "function" || en.rocoOn(this.battle)) {
      const base = Object.getPrototypeOf(this).calculateStat.call(this, statName, 0, 1, statUser);
      return this.battle.modify(Math.floor((base * Math.max(1, Math.min(109, 10 + (boost || 0)))) / 10),
        modifier || 1);
    }
    return Object.getPrototypeOf(this).calculateStat.call(this, statName, boost, modifier, statUser);
  },
}
