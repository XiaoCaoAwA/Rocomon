{
  name: "Youyi",
  num: -2026101806,
  rocoBattleSide: "roco",
  rating: 4,
  desc: "While charging, Defense and Special Defense are doubled. Other moves may be selected; another charging move executes immediately without charging again.",
  shortDesc: "While charging: Defense/Sp. Def x2; may select other moves.",
  onUpdate(pokemon) {
    const active = !!pokemon.volatiles.twoturnmove;
    if (active && !pokemon.abilityState.youyiActive) this.add("-ability", pokemon, "Youyi");
    pokemon.abilityState.youyiActive = active;
    if (active) pokemon.side.addSideCondition("rocoyouyi", pokemon, this.effect);
    else pokemon.side.removeSideCondition("rocoyouyi");
  },
  onEnd(pokemon) {
    pokemon.side.removeSideCondition("rocoyouyi");
  },
  onFaint(pokemon) {
    pokemon.side.removeSideCondition("rocoyouyi");
  },
  onBeforeMovePriority: 100,
  onBeforeMove(pokemon, target, move) {
    const pending = pokemon.volatiles.twoturnmove;
    delete pokemon.abilityState.youyiSkipCharge;
    if (pending && pending.move !== move.id) {
      if (move.flags && move.flags.charge) pokemon.abilityState.youyiSkipCharge = {move: move.id, turn: this.turn};
      pokemon.removeVolatile("twoturnmove");
    }
  },
  onChargeMove(pokemon, target, move) {
    const skip = pokemon.abilityState.youyiSkipCharge;
    if (!skip || skip.move !== move.id || skip.turn !== this.turn) return;
    delete pokemon.abilityState.youyiSkipCharge;
    return false;
  },
  onModifyDef(def, pokemon) {
    if (pokemon.volatiles.twoturnmove) return this.chainModify(2, 1);
  },
  onModifySpD(spd, pokemon) {
    if (pokemon.volatiles.twoturnmove) return this.chainModify(2, 1);
  },
  onDragOut(pokemon) {
    if (pokemon.volatiles.twoturnmove) return false;
  },
  onTrapPokemon(pokemon) {
    if (pokemon.volatiles.twoturnmove) pokemon.tryTrap();
  },
}
