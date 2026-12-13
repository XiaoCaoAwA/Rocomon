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

  ignoreImmunity: true,

  rocoEnergy: 2,
  rocoBattleSide: "both",
  flags: { protect: 1, mirror: 1, bite: 1 },
  target: "normal",
  type: "Poison",
  sideCondition: "poisonmark",

}
