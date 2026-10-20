{
  name: "Star Gather",
  rating: 2,
  desc: "The user gathers falling starlight, gaining a Star Mark stack (up to 3). Star Mark stacks are spent by moves such as Starfall Burst.",
  shortDesc: "Grants the user's side one Star Mark stack, up to 3.",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 10,
  priority: 0,
  /* 洛克能量能耗：不写就会掉进通用公式（那条只看威力/命中）。只攒 1 层，纯资源技 */
  rocoEnergy: 2,
  rocoBattleSide: "both",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
  flags: { snatch: 1 },
  target: "self",
  type: "Rock",
  sideCondition: "starmark",

  onTry(source) {
    if (!this.dex.conditions.get("starmark").exists) return false;
  },
}
