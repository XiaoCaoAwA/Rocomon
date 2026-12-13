{
  name: "Pokong",

  num: -20261004,
  rating: 4,
  desc: [
    "Skybreaker (Roco Kingdom, skill_000230): the lord's version of Tailwind — when this Pokemon",
    "acts before the target, this hit gets +75% power.",
  ],
  shortDesc: "+75% power when attacking before the target.",
  rocoBattleSide: "both",

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  onBasePower(basePower, attacker, defender, move) {
    if (!attacker || !defender || !move || move.category === "Status") return;
    const first = (move.priority || 0) > 0 || attacker.getActionSpeed() > defender.getActionSpeed();
    if (!first) return;
    return this.chainModify(1.75, 1);
  },
}
