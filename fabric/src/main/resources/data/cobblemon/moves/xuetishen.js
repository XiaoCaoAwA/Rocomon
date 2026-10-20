{
  name: "Xuetishen",
  /* 洛克百科 skill_000553「雪替身」（防御 / 冰系）：减伤70%，应对攻击：回复能量，回复值等于被应对技能能耗的2倍。 */
  desc: "雪替身（洛克王国）：减伤70%，应对攻击：回复能量，回复值等于被应对技能能耗的2倍。",
  shortDesc: "减伤70%，应对攻击：回复能量，回复值等于被应对技能能耗的2倍。",

  /* 洛克没有命中检定 —— 命中/闪避已经从战斗里移除，A 族一律必中。 */
  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,
  /* 能耗照抄百科 energy 字段，别掉进通用公式（那条只看威力/命中）。 */
  rocoEnergy: 2,
  rocoBattleSide: "both",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
  rocoSkill: "skill_000553",
  /* 洛克没有免疫 —— 官方克制表里不存在 0 倍格。这句同时也是保命：引擎的
     hitStepTypeImmunity 会拿招式系别去跑 runImmunity，而 runImmunity 只认它自己那张
     dex.data.TypeChart 里的系别名（sim/dex-data.js 的 isName 还要求首字母大写），
     roco* 不在里面时不是「按等倍算」而是直接 throw，战斗里就变成玩家看到的红字。
     真正按 3x/2x/1x 打的那步在 getEffectiveness，走 MSD 合并进来的 typecharts。 */
  ignoreImmunity: true,
  flags: {},
  target: "self",
  type: "rocoice",
  /* 百科原文「减伤70%，应对攻击：回复能量，回复值等于被应对技能能耗的2倍。」。应对（词条 1015/1016/1017）的判定发生在**双方都还没出手之前**，
     所以先手挂在引擎的 ModifyPriority 上（sim/battle.js:2197 逐招 singleEvent），
     对面这回合声明的是哪一类由 rococounter 现读 side.choice.actions 判出来。 */
  rocoDefend: true,
  rocoCounter: "attack",
  rocoReduce: 70,
  onModifyPriority(priority, pokemon) {
    const c = pokemon.battle.dex.conditions.get("rococounter");
    if (c.exists && c.succeeded(pokemon.battle, pokemon, this.effect)) {
      return priority + c.FIRST_MOVE_BONUS;
    }
    return priority;
  },
  /* 「减伤 N%」是本回合的本体效果，和应对成不成功无关（词条只把「必定先手 + 分支」挂在成功上）。
     比例塞进 volatile 状态，54 条防御招共用 rocoshield 那一枚处理器，不用一条招配一张图。
     分支挂在同一个 onHit 里：一条招只能有一个 onHit，写成两块后面那块会静默盖掉前面那块，
     表现是「有分支的防御招突然不减伤了」——所以本体和分支必须在同一个函数里排完。 */
  onHit(target, source, move) {
    const battle = source.battle;
    source.addVolatile("rocoshield", source, move);
    const st = source.volatiles.rocoshield;
    if (st) st.left = 0.30;
    const c = battle.dex.conditions.get("rococounter");
    if (!c.exists || !c.succeeded(battle, source, move)) return;
    /* 「被应对技能」就是 rococounter 判定用的那一条，同一个入口读第二次，
       免得两处认出的不是同一招（判定拿 A、算钱拿 B 那种错位在日志里是看不出来的）。 */
    const foe = c.declaredMove(battle, source);
    const cost = foe && typeof foe.rocoEnergy === "number" ? foe.rocoEnergy : 0;
    const en = battle.dex.conditions.get("rocoenergy");
    if (cost && en.exists && en.addEnergy) en.addEnergy(battle, source, cost * 2);
  },
}
