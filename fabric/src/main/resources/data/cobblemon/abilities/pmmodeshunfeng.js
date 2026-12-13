{
  onBasePower(basePower, attacker, defender, move) {
    if (!defender || attacker.side === defender.side) {
      return;
    }

    const targetAction = this.queue.willMove(defender);
    if (!targetAction || !targetAction.move) {
      return;
    }

    return this.chainModify([3, 2]);
  },

  flags: {},

  name: "pmmodeshunfeng",

  rating: 3,

  num: 10303,
}
