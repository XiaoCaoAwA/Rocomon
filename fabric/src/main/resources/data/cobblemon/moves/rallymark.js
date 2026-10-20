{
  name: "Rally Mark",
  rating: 2,
  desc: "The user rallies its side with a war cry, marking itself. Every move the marked side uses gains 10% power per stack, up to 3 stacks.",
  shortDesc: "Grants the user's side an Attack Mark: +10% move power per stack.",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,
  /* 洛克能量能耗：不写就会掉进通用公式（那条只看威力/命中）。全队增伤的起手，洛克 358 个技能的众数 */
  rocoEnergy: 3,
  rocoBattleSide: "both",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
  flags: { snatch: 1, sound: 1 },
  target: "self",
  type: "Normal",
  sideCondition: "attackmark",

  onTry(source) {
    /* COBBLED: a Condition only resolves from the engine's own data tables, which a stock */
    /* Cobblemon datapack cannot write to. Fail loudly instead of pretending to mark. */
    if (!this.dex.conditions.get("attackmark").exists) return false;
  },
}
