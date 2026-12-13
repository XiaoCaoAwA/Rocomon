{
  onStart(pokemon) {
    const foeHasPendingMove = pokemon.foes().some(
      foe => this.queue.willMove(foe)
    );

    this.effectState.blockTurn =
      this.turn === 0 || !foeHasPendingMove
        ? this.turn + 1
        : this.turn;

    this.add("-ability", pokemon, "pmmodezhuazhunile");
  },

  onFoeTryMove(target) {
    if (this.turn !== this.effectState.blockTurn) {
      return;
    }

    this.add(
      "-activate",
      this.effectState.target,
      "ability: pmmodezhuazhunile"
    );

    this.add(
      "-message",
      `${target.name} 被抓住了，本回合无法行动！`
    );

    return false;
  },

  onDeductPP(target, source, move) {
    if (!target || !source || !move) {
      return;
    }

    if (source.side === target.side) {
      return;
    }

    return 1;
  },

  flags: {},

  name: "pmmodezhuazhunile",

  rating: 3,

  num: 10301,
}
