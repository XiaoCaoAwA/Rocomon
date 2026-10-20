{
  name: "Kunfu",
  /* 洛克百科 skill_000639「捆缚」（状态 / 虫系）：敌方获得2层中毒，获得1次奉献：敌方获得2层中毒。 */
  desc: "捆缚（洛克王国）：敌方获得2层中毒，获得1次奉献：敌方获得2层中毒。",
  shortDesc: "敌方获得2层中毒，获得1次奉献：敌方获得2层中毒。",

  /* 洛克没有命中检定 —— 命中/闪避已经从战斗里移除，A 族一律必中。 */
  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,
  /* 能耗照抄百科 energy 字段，别掉进通用公式（那条只看威力/命中）。 */
  rocoEnergy: 2,
  rocoBattleSide: "roco",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
  rocoSkill: "skill_000639",
  /* 洛克没有免疫 —— 官方克制表里不存在 0 倍格。这句同时也是保命：引擎的
     hitStepTypeImmunity 会拿招式系别去跑 runImmunity，而 runImmunity 只认它自己那张
     dex.data.TypeChart 里的系别名（sim/dex-data.js 的 isName 还要求首字母大写），
     roco* 不在里面时不是「按等倍算」而是直接 throw，战斗里就变成玩家看到的红字。
     真正按 3x/2x/1x 打的那步在 getEffectiveness，走 MSD 合并进来的 typecharts。 */
  ignoreImmunity: true,
  flags: {},
  target: "normal",
  type: "rocobug",

  /* 效果模板：这一招的附加效果全在下面这张表里 —— verb 的语义、顺序、为什么分两半，
     都写在 conditions/rocofx.js 那一页。洛克口径一层 = ±10%（不是宝可梦那张 ±6 阶级表），
     所以段位那类折算在 plan_roco_moves 里做完才进这张表，这里只发数。 */
  rocoFx: {fengxian: true},
  /* 给出侧只声明**哪一档 + 几次**两栏（甲方 2026-10-16 Q1「一档一系数，一个系数一个出处」）：
     这一档每层给多少（档位 poison = 每层 +2）属于**档位**、不属于这一招 ⇒ 只写在账本的 `fxCoef` 上。
     结算链固定三步：招式报档名与次数 → 账本查系数 → 结算得到收益。
     旧那两份一起退役：招式上再抄一份系数就是第二本账（顶到 99 点时账上会读出 990，
     而屏上要说 99/99）；而印记层数那一栏管的是「叠几层」，奉献叠的是**点数**，
     数的是同一个 rocoFengxianTimes。 */
  rocoFengxian: "poison",
  rocoFengxianTimes: 1,
  rocoMark: "poisonmark",
  rocoMarkStacks: 2,
  onHit(target, source, move) {
    const battle = source.battle;
    const fx = battle.dex.conditions.get("rocofx");
    /* 本体那半句（捆缚「敌方获得2层中毒」）挂在**对面**，奉献记在**自己这一侧**
       —— 词条 1009「使**己方队伍**中所有的…」，两侧不同 ⇒ 分两条 verb 发。
       层数不写在这一行：`rocoMarkStacks` 由印记自己的 markStackTotal 一次算完，
       一次 addSideCondition 只发一条 -sidestart（铁律 #22：每行固定停 2 秒）。
       守卫用 `target.hp` 不用 return：这一发把对面打死时不该再刻中毒，
       但奉献那一点仍要记（打死人那发照样给了己方队伍资源）。 */
    if (target && target.side && target.hp)
      target.side.addSideCondition("poisonmark", source, move);
    if (fx.exists && fx.apply) fx.apply(battle, source, target, move, "self");
  },
}
