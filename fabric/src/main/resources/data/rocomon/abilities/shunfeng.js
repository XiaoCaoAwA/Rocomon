{
  name: "Shunfeng",

  num: -20261004,
  rating: 4,
  desc: [
    "Tailwind (Roco Kingdom, skill_000045): when this Pokemon acts before the target, this hit gets +50% power.",
  ],
  shortDesc: "+50% power when attacking before the target.",
  rocoBattleSide: "both",

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  onBasePower(basePower, attacker, defender, move) {
    if (!attacker || !defender || !move || move.category === "Status") return;
    const first = this.__gbRocoEnabled
      ? this.dex.conditions.get("rocooptics").movedFirst(this, attacker, defender, move)
      : (move.priority || 0) > 0 || attacker.getActionSpeed() > defender.getActionSpeed();
    if (!first) return;
    return this.chainModify(1.5, 1);
  },
}
