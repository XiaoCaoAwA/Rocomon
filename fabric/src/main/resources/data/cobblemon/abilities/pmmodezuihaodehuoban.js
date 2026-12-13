{
  onStart(pokemon) {
    this.effectState.pmmodezuihaodehuobanTriggered = false;
  },
  onSourceHit(target, source, move) {
    if (!source || !target || !move) {
      return;
    }
    if (move.category === "Status") {
      return;
    }
    if (this.effectState.pmmodezuihaodehuobanTriggered) {
      return;
    }
    const typeMod = this.dex.getEffectiveness(move, target);

    if (typeMod <= 0) {
      return;
    }

    const stats = [
      "atk",
      "def",
      "spa",
      "spd",
      "spe",
      "accuracy",
      "evasion",
    ];

    for (let i = stats.length - 1; i > 0; i--) {
      const j = this.random(i + 1);
      [stats[i], stats[j]] = [stats[j], stats[i]];
    }

    const boost = {};

    for (const stat of stats.slice(0, 3)) {
      boost[stat] = 1;
    }

    this.boost(boost, source, source);

    this.effectState.pmmodezuihaodehuobanTriggered = true;

    this.add(
      "-activate",
      source,
      "ability: pmmodezuihaodehuoban"
    );

    this.add(
      "-message",
      `${source.name} 造成了克制伤害，随机提升了三项能力！`
    );
  },

  onAfterMove(source, target, move) {
    this.effectState.pmmodezuihaodehuobanTriggered = false;
  },

  flags: {},
  name: "pmmodezuihaodehuoban",
  rating: 3,
  num: 10300,
}
