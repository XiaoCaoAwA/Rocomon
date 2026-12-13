{
  onDamagingHit(damage, target, source, move) {
    if (!damage || damage <= 0) {
      return;
    }

    if (this.effectState.activatedThisMove === move) {
      return;
    }

    this.effectState.activatedThisMove = move;

    this.boost(
      {spe: 1},
      target,
      target
    );
  },

  onAfterMove() {
    this.effectState.activatedThisMove = false;
  },

  flags: {},

  name: "pmmodewuyouwulv",

  rating: 2,

  num: 10302,
}
