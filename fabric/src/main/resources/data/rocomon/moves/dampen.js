{
  name: "Dampen",
  rating: 2,
  desc: "The user dampens itself, gaining 1 stack of Wet Mark. In Roco mode each stack reduces move costs by 1, to a minimum of 0. Up to 99 stacks.",
  shortDesc: "Gains 1 Wet Mark. In Roco mode each stack reduces move costs by 1.",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 20,
  priority: 0,

  rocoEnergy: 4,
  rocoBattleSide: "both",
  flags: { snatch: 1 },
  target: "self",
  type: "Water",
  sideCondition: "wetmark",

  onTry(source) {

    if (!this.dex.conditions.get("wetmark").exists) return false;
  },
}
