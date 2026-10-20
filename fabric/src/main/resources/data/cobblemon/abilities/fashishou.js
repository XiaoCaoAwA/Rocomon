{
  name: "Fashishou",
  num: -2026101802,
  rocoBattleSide: "both",
  rating: 4,
  desc: "After a damaging attack hits, lower each of the target's already negative stat stages by one. Once per target per move.",
  shortDesc: "Damaging attacks deepen the target's existing stat drops by 1.",
  onSourceDamagingHit(damage, target, source, move) {
    if (!damage || !target.hp || !source || source.isAlly(target) || move.category === "Status") return;
    if (!move.fashishouTargets) move.fashishouTargets = [];
    if (move.fashishouTargets.includes(target)) return;
    move.fashishouTargets.push(target);
    const drops = {};
    for (const stat of Object.keys(target.boosts)) {
      if (target.boosts[stat] < 0) drops[stat] = -1;
    }
    if (!Object.keys(drops).length) return;
    const possible = target.getCappedBoost(drops);
    if (!Object.keys(possible).some(stat => possible[stat] < 0)) return;
    this.add("-ability", source, "Fashishou");
    this.boost(drops, target, source, this.effect);
  },
}
