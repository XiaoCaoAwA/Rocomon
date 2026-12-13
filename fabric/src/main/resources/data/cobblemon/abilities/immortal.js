{
  name: "Immortal",
  num: -20260922,
  rating: 4,
  desc: "When this Pokemon faints, it is revived at the end of the fourth following turn with half of its maximum HP, once per battle. Its status is cured by the revival.",
  shortDesc: "Revives 4 turns after fainting, at half max HP. Once per battle.",
  rocoBattleSide: "both",

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  onFaint(pokemon) {
    const state = pokemon.abilityState;
    if (state.immortalUsed) return;

    state.immortalUsed = true;
    const side = pokemon.side;
    side.addSideCondition("immortalwait", pokemon, this.effect);
    const pending = side.sideConditions.immortalwait;
    if (!pending) return;
    if (!pending.pending) pending.pending = [];
    pending.pending.push({ mon: pokemon, dueTurn: this.turn + 4 });

  },

  onSwitchIn(pokemon) {
    if (pokemon.abilityState.immortalUsed === undefined) pokemon.abilityState.immortalUsed = false;
  },
}
