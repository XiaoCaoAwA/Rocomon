{
  name: "Gangtiehongliu",
  /* 洛克百科 skill_000471「钢铁洪流」（攻击 / 机械系）：造成物伤，本技能位于1号位时威力+90，传动2。 */
  desc: "钢铁洪流（洛克王国）：造成物伤，本技能位于1号位时威力+90，传动2。",
  shortDesc: "造成物伤，本技能位于1号位时威力+90，传动2。",

  /* 洛克没有命中检定 —— 命中/闪避已经从战斗里移除，A 族一律必中。 */
  accuracy: true,
  basePower: 70,
  category: "Physical",
  pp: 15,
  priority: 0,
  /* 能耗照抄百科 energy 字段，别掉进通用公式（那条只看威力/命中）。 */
  rocoEnergy: 3,
  rocoBattleSide: "roco",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
  rocoSkill: "skill_000471",
  /* 洛克没有免疫 —— 官方克制表里不存在 0 倍格。这句同时也是保命：引擎的
     hitStepTypeImmunity 会拿招式系别去跑 runImmunity，而 runImmunity 只认它自己那张
     dex.data.TypeChart 里的系别名（sim/dex-data.js 的 isName 还要求首字母大写），
     roco* 不在里面时不是「按等倍算」而是直接 throw，战斗里就变成玩家看到的红字。
     真正按 3x/2x/1x 打的那步在 getEffectiveness，走 MSD 合并进来的 typecharts。 */
  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocomachine",
  /* 百科原文「造成物伤，本技能位于1号位时威力+90，传动2。」。
     传动（词条 1033）：这一格每回合开始往下挪 2 格。位移量 = 本方在场宠所有非聚能格
     rocoDrive 的**和**（百科「该效果可叠加」），由 conditions/rocodrive.js 在 BeforeTurn
     对整个 moveSlots 做线性回绕，并同步改 baseMoveSlots —— pokemon.js:1114 clearVolatile
     会拿 base 覆盖 moveSlots，不一起动就是换一场人打回原形。
     号位是每次重算的**位置状态**：这套位移不占 chip、不发 -sidestart
     （一条 -sidestart 在 Cobblemon 那边固定停 2 秒），所以传动本身不吃停顿。 */
  rocoDrive: 2,
  /* 「位于 1 号位时威力+90」：n 数的是**跳过聚能格之后**的第几格（1-based），
     和屏上那四格、和 |request| 里的顺序同一个口径（side.js:364 chooseMove("move N")）。
     读的是当前号位，不是学习表里的原号位 —— 传动挪走之后这半句就该掉线。 */
  basePowerCallback(pokemon, _target, move) {
    let n = 0;
    for (const s of pokemon.moveSlots) {
      if (!s || s.id === "jueneng") continue;
      n++;
      if (s.id === move.id) return n === 1 ? 160 : 70;
    }
    return 70;
  },
}
