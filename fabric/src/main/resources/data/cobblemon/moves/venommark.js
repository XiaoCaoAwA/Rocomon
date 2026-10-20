{
  name: "Venom Mark",
  rating: 2,
  desc: "The user bites the target while injecting venom. The target's side gains a Poison Mark, or an existing one gains a stack.",
  shortDesc: "Hits, then applies a Poison Mark (3% max HP per stack each turn) to the target's side.",

  accuracy: 100,
  basePower: 45,
  category: "Physical",
  pp: 15,
  priority: 0,
  /* 同 starfallburst：这条系别是原生 Poison，官方表里 Poison→机械是免疫码，不钉就整条判死。 */
  ignoreImmunity: true,
  /* 洛克能量能耗：不写就会掉进通用公式（那条只看威力/命中）。45 威力 + 上 1 层 */
  rocoEnergy: 2,
  rocoBattleSide: "both",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
  flags: { protect: 1, mirror: 1, bite: 1 },
  target: "normal",
  type: "Poison",
  sideCondition: "poisonmark",

  /* Unlike the pure status moves below, this one still deals its damage on a client with no */
  /* Condition patcher (Mega Showdown or equivalent): only the mark is missing there, so the */
  /* move must not fail outright. */
}
