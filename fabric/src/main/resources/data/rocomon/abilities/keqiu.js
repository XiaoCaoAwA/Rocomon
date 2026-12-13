{
  name: "Keqiu",

  num: -20261004,
  rating: 4,
  desc: [
    "Craving (Roco Kingdom, skill_000058): on entering the field this Pokemon gains 50% lifesteal.",
    "The account lives on the Pokemon (pokemon.m.rocoDrain) and rocogain clears it on switch-out,",
    "so every entry re-applies it and it never leaks to the next Pokemon in the slot.",
  ],
  shortDesc: "On switch-in: gain 50% lifesteal until this Pokemon leaves the field.",
  rocoBattleSide: "both",
  rocoNativeDesc: true,

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  onStart(pokemon) {
    const battle = pokemon.battle || this.battle;

    if (!this.effect.rocoOn(pokemon)) return;
    const gain = battle.dex.conditions.get("rocogain");
    if (!gain.exists) return;
    gain.setDrain(battle, pokemon, 50);
  },

  rocoOn(pokemon) {
    const battle = pokemon && pokemon.battle;
    if (!battle) return true;
    const gateNow = battle.dex.conditions.get("rocoenergy");
    return true;
  },

  onAfterMoveSecondarySelf(source, target, move) {
    if (!source || !move || move.category === "Status") return;
    if (this.effect.rocoOn(source)) return;
    const total = move.totalDamage || 0;
    if (total <= 0) return;
    const amount = Math.floor(total * 0.5);
    if (amount <= 0) return;
    this.heal(amount, source, source, move);
  },
}
