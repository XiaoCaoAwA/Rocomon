{
  name: "Luoyin",
  num: -2026101807,
  rocoBattleSide: "both",
  rating: 3,
  flags: { breakable: 1 },
  desc: "Damage taken from super-effective moves is reduced by 25%.",
  shortDesc: "Super-effective damage taken x0.75.",
  onSourceModifyDamage(damage, source, target, move) {
    if (target.getMoveHitData(move).typeMod > 0) return this.chainModify(3, 4);
  },
  onDamagingHit(damage, target, source, move) {
    if (damage > 0 && target.getMoveHitData(move).typeMod > 0) this.add("-ability", target, "Luoyin");
  },
}
