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

  rocoEnergy: 2,
  rocoBattleSide: "both",
  flags: { snatch: 1 },
  target: "self",
  type: "Rock",
  sideCondition: "starmark",

  onTry(source) {
    if (!this.dex.conditions.get("starmark").exists) return false;
  },
}
