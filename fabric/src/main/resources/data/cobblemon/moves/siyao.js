{
  name: "Siyao",
  /* 洛克百科 skill_000770「撕咬」（攻击 / 恶系）：造成物伤，3连击，若自己的生命低于50%，本次技能连击数+2。 */
  desc: "撕咬（洛克王国）：造成物伤，3连击，若自己的生命低于50%，本次技能连击数+2。",
  shortDesc: "造成物伤，3连击，若自己的生命低于50%，本次技能连击数+2。",

  /* 洛克没有命中检定 —— 命中/闪避已经从战斗里移除，A 族一律必中。 */
  accuracy: true,
  basePower: 20,
  category: "Physical",
  pp: 15,
  priority: 0,
  /* 百科原文写「3连击」，段数直接给引擎的 multihit。 */
  multihit: 3,
  /* 能耗照抄百科 energy 字段，别掉进通用公式（那条只看威力/命中）。 */
  rocoEnergy: 3,
  rocoBattleSide: "roco",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
  rocoSkill: "skill_000770",
  /* 洛克没有免疫 —— 官方克制表里不存在 0 倍格。这句同时也是保命：引擎的
     hitStepTypeImmunity 会拿招式系别去跑 runImmunity，而 runImmunity 只认它自己那张
     dex.data.TypeChart 里的系别名（sim/dex-data.js 的 isName 还要求首字母大写），
     roco* 不在里面时不是「按等倍算」而是直接 throw，战斗里就变成玩家看到的红字。
     真正按 3x/2x/1x 打的那步在 getEffectiveness，走 MSD 合并进来的 typecharts。 */
  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocodark",

  /* 效果模板：这一招的附加效果全在下面这张表里 —— verb 的语义、顺序、为什么分两半，
     都写在 conditions/rocofx.js 那一页。洛克口径一层 = ±10%（不是宝可梦那张 ±6 阶级表），
     所以段位那类折算在 plan_roco_moves 里做完才进这张表，这里只发数。 */
  rocoFx: {combo: 2, hpBelow: 50},
  /* 出手前那一半：引擎先跑 ModifyMove 再算伤害，威力/段数/本次吸血必须在这里改，
     放进 onHit 就变成"打完才生效"（撕咬那格量过）。 */
  onModifyMove(move, attacker) {
    const fx = attacker.battle.dex.conditions.get("rocofx");
    if (fx.exists && fx.preMove) fx.preMove(attacker.battle, attacker, move);
  },
  onHit(target, source, move) {
    const battle = source.battle;
    const fx = battle.dex.conditions.get("rocofx");
    if (fx.exists && fx.apply) fx.apply(battle, source, target, move, "self");
  },
}
