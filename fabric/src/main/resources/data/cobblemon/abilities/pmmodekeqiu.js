{
  onSourceAfterDamage(damage, target, source, move) {
    if (!damage || damage <= 0 || !source || !move) {
      return;
    }

    if (move.category === "Status") {
      return;
    }

    this.heal(Math.floor(damage / 2), source);
  },

  flags: {},

  name: "pmmodekeqiu",

  rating: 3,

  num: 10304,
}
