{
  name: "Rally Mark",
  rating: 2,
  desc: "The user rallies its side with a war cry, marking itself. Every move the marked side uses gains 10% power per stack, carrying over when switching.",
  shortDesc: "Grants the user's side an Attack Mark: +10% move power per stack.",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 3,
  rocoBattleSide: "both",
  flags: { snatch: 1, sound: 1 },
  target: "self",
  type: "Normal",
  sideCondition: "attackmark",

  onTry(source) {

    if (!this.dex.conditions.get("attackmark").exists) return false;
  },
}
