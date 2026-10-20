{
  name: "Niehechuandi",
  /* 洛克百科 skill_000483「啮合传递」（状态 / 机械系）：自己获得速度+30，本技能位于1号或3号位时额外获得物攻+80%，传动1。 */
  desc: "啮合传递（洛克王国）：自己获得速度+30，本技能位于1号或3号位时额外获得物攻+80%，传动1。",
  shortDesc: "自己获得速度+30，本技能位于1号或3号位时额外获得物攻+80%，传动1。",

  /* 洛克没有命中检定 —— 命中/闪避已经从战斗里移除，A 族一律必中。 */
  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,
  /* 能耗照抄百科 energy 字段，别掉进通用公式（那条只看威力/命中）。 */
  rocoEnergy: 1,
  rocoBattleSide: "roco",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
  rocoSkill: "skill_000483",
  /* 洛克没有免疫 —— 官方克制表里不存在 0 倍格。这句同时也是保命：引擎的
     hitStepTypeImmunity 会拿招式系别去跑 runImmunity，而 runImmunity 只认它自己那张
     dex.data.TypeChart 里的系别名（sim/dex-data.js 的 isName 还要求首字母大写），
     roco* 不在里面时不是「按等倍算」而是直接 throw，战斗里就变成玩家看到的红字。
     真正按 3x/2x/1x 打的那步在 getEffectiveness，走 MSD 合并进来的 typecharts。 */
  ignoreImmunity: true,
  flags: {},
  target: "self",
  type: "rocomachine",
  /* 百科原文「自己获得速度+30，本技能位于1号或3号位时额外获得物攻+80%，传动1。」。
     传动（词条 1033）：这一格每回合开始往下挪 1 格。位移量 = 本方在场宠所有非聚能格
     rocoDrive 的**和**（百科「该效果可叠加」），由 conditions/rocodrive.js 在 BeforeTurn
     对整个 moveSlots 做线性回绕，并同步改 baseMoveSlots —— pokemon.js:1114 clearVolatile
     会拿 base 覆盖 moveSlots，不一起动就是换一场人打回原形。
     号位是每次重算的**位置状态**：这套位移不占 chip、不发 -sidestart
     （一条 -sidestart 在 Cobblemon 那边固定停 2 秒），所以传动本身不吃停顿。 */
  rocoDrive: 1,
  /* 非伤害那一条：号位判定挂在**段位**上，不挂在威力上（这套盘里只有它这么写）。
     加成折成段数按本包 0.4.47 起的洛克口径 —— 一层 = ±10%，不是宝可梦那张 ±6 阶级表，
     所以「速度+30」是 3 段、「物攻+80%」是 8 段（折算是 plan_roco_moves.famDrive 算的，
     这里只发数）。走 battle.boost 而不是 pokemon.boostBy：后者只改字段不发机器行，
     段位条和战斗文字都不会跟着动（0.4.82 那条量过的病）。 */
  onHit(target, source, move) {
    let n = 0, on = false;
    for (const s of source.moveSlots) {
      if (!s || s.id === "jueneng") continue;
      n++;
      if (s.id === move.id) { on = n === 1 || n === 3; break; }
    }
    this.boost({spe: 3}, source, source, move);
    if (on) this.boost({atk: 8}, source, source, move);
  },
}
