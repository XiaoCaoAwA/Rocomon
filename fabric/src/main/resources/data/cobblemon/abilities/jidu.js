{
  name: "Jidu",
  num: -2026101808,
  rocoBattleSide: "both",
  rating: 4,
  desc: "While charging a two-turn move, other moves can be selected. A different charging move executes immediately without charging again.",
  shortDesc: "May select other moves while charging.",
  onUpdate(pokemon) {
    const active = !!pokemon.volatiles.twoturnmove;
    if (active && !pokemon.abilityState.jiduActive) this.add("-ability", pokemon, "Jidu");
    pokemon.abilityState.jiduActive = active;
  },
  onBeforeMovePriority: 100,
  onBeforeMove(pokemon, target, move) {
    const pending = pokemon.volatiles.twoturnmove;
    delete pokemon.abilityState.jiduSkipCharge;
    if (pending && pending.move !== move.id) {
      if (move.flags && move.flags.charge) pokemon.abilityState.jiduSkipCharge = {move: move.id, turn: this.turn};
      pokemon.removeVolatile("twoturnmove");
    }
  },
  onChargeMove(pokemon, target, move) {
    const skip = pokemon.abilityState.jiduSkipCharge;
    if (!skip || skip.move !== move.id || skip.turn !== this.turn) return;
    delete pokemon.abilityState.jiduSkipCharge;
    return false;
  },
  onDragOut(pokemon) {
    if (pokemon.volatiles.twoturnmove) return false;
  },
  onTrapPokemon(pokemon) {
    if (pokemon.volatiles.twoturnmove) pokemon.tryTrap();
  },
}
