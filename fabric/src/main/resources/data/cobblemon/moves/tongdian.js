{
  name: "Tongdian",
  /* 洛克百科 skill_000606「通电」（攻击 / 电系）：造成物伤，敌方获得1层引电。 */
  desc: "通电（洛克王国）：造成物伤，敌方获得1层引电。",
  shortDesc: "造成物伤，敌方获得1层引电。",

  /* 洛克没有命中检定 —— 命中/闪避已经从战斗里移除，A 族一律必中。 */
  accuracy: true,
  basePower: 75,
  category: "Physical",
  pp: 15,
  priority: 0,
  /* 能耗照抄百科 energy 字段，别掉进通用公式（那条只看威力/命中）。 */
  rocoEnergy: 3,
  rocoBattleSide: "both",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
  rocoSkill: "skill_000606",
  /* 洛克没有免疫 —— 官方克制表里不存在 0 倍格。这句同时也是保命：引擎的
     hitStepTypeImmunity 会拿招式系别去跑 runImmunity，而 runImmunity 只认它自己那张
     dex.data.TypeChart 里的系别名（sim/dex-data.js 的 isName 还要求首字母大写），
     roco* 不在里面时不是「按等倍算」而是直接 throw，战斗里就变成玩家看到的红字。
     真正按 3x/2x/1x 打的那步在 getEffectiveness，走 MSD 合并进来的 typecharts。 */
  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocoelectric",
  /* 百科原文「造成物伤，敌方获得1层引电。」。层数不在招式里硬写：sideCondition 让引擎走印记自己的
     onSideStart（第一层）/ onSideRestart（往上叠），连击招因此天然每击一层。 */
  sideCondition: "indictmark",
  rocoMark: "indictmark",
}
