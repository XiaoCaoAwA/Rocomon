{
  name: "Freeze Charge",

  rocoModifyMoveCost(battle, pokemon, move, cost) {
    const s = pokemon && pokemon.side && pokemon.side.sideConditions &&
      pokemon.side.sideConditions.freezecharge;
    return cost + (s && s.plus ? s.plus : 0);
  },

  onSideStart() {
    this.effectState.plus = 1;
  },

  onSideRestart() {
    if (this.effectState.plus >= 99) return false;
    this.effectState.plus = (this.effectState.plus || 0) + 1;
    return true;
  },
}
