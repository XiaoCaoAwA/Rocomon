{
  name: "Huiliu",
  /* 洛克百科 skill_000447「汇流」（状态 / 水系）：雨天的回合数延长4回合，应对防御：改为延长8回合。 */
  desc: "汇流（洛克王国）：雨天的回合数延长4回合，应对防御：改为延长8回合。",
  shortDesc: "雨天的回合数延长4回合，应对防御：改为延长8回合。",

  /* 洛克没有命中检定 —— 命中/闪避已经从战斗里移除，A 族一律必中。 */
  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,
  /* 能耗照抄百科 energy 字段，别掉进通用公式（那条只看威力/命中）。 */
  rocoEnergy: 1,
  rocoBattleSide: "both",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
  rocoSkill: "skill_000447",
  /* 洛克没有免疫 —— 官方克制表里不存在 0 倍格。这句同时也是保命：引擎的
     hitStepTypeImmunity 会拿招式系别去跑 runImmunity，而 runImmunity 只认它自己那张
     dex.data.TypeChart 里的系别名（sim/dex-data.js 的 isName 还要求首字母大写），
     roco* 不在里面时不是「按等倍算」而是直接 throw，战斗里就变成玩家看到的红字。
     真正按 3x/2x/1x 打的那步在 getEffectiveness，走 MSD 合并进来的 typecharts。 */
  ignoreImmunity: true,
  flags: {},
  target: "all",
  type: "rocowater",
  /* 百科原文「雨天的回合数延长4回合，应对防御：改为延长8回合。」。这是百科里唯一一条改天气**时长**的招，其余四条是 setter。
     天气的账本在 field.weatherState.duration 上：sim/field.js:86 写进条件自己的 duration，
     sim/battle.js:345 每回合 -1，归零就 handler.end 收场 —— 延长就是把这个数往后推，
     不新造第二个计时器（造了就得再回答一次「两场雨同时下时谁说了算」）。
     target 给 all 所以引擎走的是 onHitField 那一条（sim/battle-actions.js:1635：
     target==="all" 时 onHit 根本不会被调），别把效果写进 onHit —— 那是条永不触发的死路。
     没在下雨时它就是条空招：只延长、不造天气。没有计时器的天气（特性挂的那种，duration 为 0）
     也延长不了 —— 给它加个数等于凭空安一个假倒计时。 */
  rocoCounter: "defend",
  rocoExtendWeather: "rocorain",
  rocoExtend: 4,
  rocoExtendCounter: 8,
  /* 应对防御（词条 1017）成功时「本次行动必定先手」，判定借 rococounter 那把公共闸，
     和 0.4.60 的防御招共用一份实现，不在招式里再写一遍对面这回合声明的是什么。 */
  onModifyPriority(priority, pokemon) {
    const c = pokemon.battle.dex.conditions.get("rococounter");
    if (c.exists && c.succeeded(pokemon.battle, pokemon, this.effect)) {
      return priority + c.FIRST_MOVE_BONUS;
    }
    return priority;
  },
  onHitField(target, source, move) {
    const battle = source.battle;
    const field = battle.field;
    if (field.weather !== "rocorain") return;
    if (!field.weatherState.duration) return;
    let extra = 4;
    const c = battle.dex.conditions.get("rococounter");
    if (c.exists && c.succeeded(battle, source, move)) extra = 8;
    field.weatherState.duration += extra;
    this.debug("汇流：雨天延长 " + extra + " 回合，延长后还剩 " + field.weatherState.duration + " 回合");
    return true;
  },
}
