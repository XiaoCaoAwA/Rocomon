{
  name: "Keqiu",

  num: -20261004,
  rating: 4,
  desc: "Craving (Roco Kingdom, skill_000058): this ability grants 50% lifesteal. It stacks with lifesteal buffs and cannot be copied, dispelled or transferred as a buff.",
  shortDesc: "Restores 50% of the damage dealt by attacks.",
  rocoBattleSide: "both",
  rocoNativeDesc: true,

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  /* Roco Gain includes this ability when settling the attack in Roco mode. */
  onAfterMoveSecondarySelf(source, target, move) {
    if (!source || !move || move.category === "Status") return;
    if (source.battle?.__gbRocoEnabled !== false) return;
    const total = move.totalDamage || 0;
    if (total <= 0) return;
    const amount = Math.floor(total * 0.5);
    if (amount <= 0) return;
    this.heal(amount, source, source, move);
  },
}
