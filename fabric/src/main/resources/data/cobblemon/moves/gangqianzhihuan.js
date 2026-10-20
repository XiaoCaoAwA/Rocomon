{
  name: "Gangqianzhihuan",
  /* 洛克百科 skill_000472「杠杆置换」（状态 / 机械系）：自己回复2能量，交换两侧技能位置。 */
  desc: "杠杆置换（洛克王国）：自己回复2能量，交换两侧技能位置。",
  shortDesc: "自己回复2能量，交换两侧技能位置。",

  /* 洛克没有命中检定 —— 命中/闪避已经从战斗里移除，A 族一律必中。 */
  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,
  /* 能耗照抄百科 energy 字段，别掉进通用公式（那条只看威力/命中）。 */
  rocoEnergy: 0,
  rocoBattleSide: "roco",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
  rocoSkill: "skill_000472",
  /* 洛克没有免疫 —— 官方克制表里不存在 0 倍格。这句同时也是保命：引擎的
     hitStepTypeImmunity 会拿招式系别去跑 runImmunity，而 runImmunity 只认它自己那张
     dex.data.TypeChart 里的系别名（sim/dex-data.js 的 isName 还要求首字母大写），
     roco* 不在里面时不是「按等倍算」而是直接 throw，战斗里就变成玩家看到的红字。
     真正按 3x/2x/1x 打的那步在 getEffectiveness，走 MSD 合并进来的 typecharts。 */
  ignoreImmunity: true,
  flags: {},
  target: "self",
  type: "rocomachine",

  /* 效果模板：这一招的附加效果全在下面这张表里 —— verb 的语义、顺序、为什么分两半，
     都写在 conditions/rocofx.js 那一页。洛克口径一层 = ±10%（不是宝可梦那张 ±6 阶级表），
     所以段位那类折算在 plan_roco_moves 里做完才进这张表，这里只发数。 */
  rocoFx: {energy: 2, swap: "pair"},
  onHit(target, source, move) {
    const battle = source.battle;
    const fx = battle.dex.conditions.get("rocofx");
    if (fx.exists && fx.apply) fx.apply(battle, source, target, move, "self");
  },
}
