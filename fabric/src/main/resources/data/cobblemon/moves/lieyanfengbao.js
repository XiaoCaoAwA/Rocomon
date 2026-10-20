{
  name: "Lieyanfengbao",
  /* 洛克百科 skill_000400「烈焰风暴」（攻击 / 火系）：造成魔伤，敌方获得6层灼烧。 */
  desc: "烈焰风暴（洛克王国）：造成魔伤，敌方获得6层灼烧。",
  shortDesc: "造成魔伤，敌方获得6层灼烧。",

  /* 洛克没有命中检定 —— 命中/闪避已经从战斗里移除，A 族一律必中。 */
  accuracy: true,
  basePower: 75,
  category: "Special",
  pp: 15,
  priority: 0,
  /* 能耗照抄百科 energy 字段，别掉进通用公式（那条只看威力/命中）。 */
  rocoEnergy: 4,
  rocoBattleSide: "roco",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
  rocoSkill: "skill_000400",
  /* 洛克没有免疫 —— 官方克制表里不存在 0 倍格。这句同时也是保命：引擎的
     hitStepTypeImmunity 会拿招式系别去跑 runImmunity，而 runImmunity 只认它自己那张
     dex.data.TypeChart 里的系别名（sim/dex-data.js 的 isName 还要求首字母大写），
     roco* 不在里面时不是「按等倍算」而是直接 throw，战斗里就变成玩家看到的红字。
     真正按 3x/2x/1x 打的那步在 getEffectiveness，走 MSD 合并进来的 typecharts。 */
  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocofire",
  /* 百科原文「造成魔伤，敌方获得6层灼烧。」—— 一击给 6 层，不是一层。层数写在 rocoMarkStacks 上，
     招式只递一次，印记自己一次把 min(封顶, 现有+给的) 算完：
     一条 -sidestart 带总层数（每条在 Cobblemon 那边固定停 2 秒，别按层发）。
     走 addSideCondition 而不是直接改 stacks，是为了让印记自己的免疫判定、
     同极互斥和封顶那三道闸照常跑一遍。 */
  rocoMark: "burnmark",
  rocoMarkStacks: 6,
  onHit(target, source, move) {
    if (!target || !target.side || !target.hp) return;
    target.side.addSideCondition("burnmark", source, move);
  },
}
