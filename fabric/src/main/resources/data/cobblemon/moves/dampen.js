{
  name: "Dampen",
  rating: 2,
  desc: "The user dampens itself, gaining 1 stack of Wet Mark. While a Wet Mark is on the slot, every move there costs 1 less energy.",
  shortDesc: "Gains the user's side 1 Wet Mark stack: all moves in the slot cost 1 less energy.",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 20,
  priority: 0,
  /* 洛克能量能耗：不写就会掉进通用公式（那条只看威力/命中）。百科 energy=4 照抄 */
  rocoEnergy: 4,
  rocoBattleSide: "both",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
  flags: { snatch: 1 },
  target: "self",
  type: "Water",
  sideCondition: "wetmark",

  onTry(source) {
    /* COBBLED: a Condition only resolves from the engine's own data tables, which a stock */
    /* Cobblemon datapack cannot write to. Fail loudly instead of pretending to mark. */
    if (!this.dex.conditions.get("wetmark").exists) return false;
  },
}
