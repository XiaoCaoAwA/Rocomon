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
