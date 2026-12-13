{
  name: "Wuyouwulv",
  rating: 3,
  onDamagePriority: -30,
  onDamage(damage, target, source, effect) {
    if (!effect || effect.effectType !== "Move" || !source || source === target || damage <= 0) return;
    this.boost({spe: 1}, target, target, this.effect);
    this.boost({atk: -1}, source, target, this.effect);
  }
}
