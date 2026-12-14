{
  name: "Roco Chart",

  effectType: "SideCondition",

  /* Same correspondence as Bloodline.primary. Convert only at calculation
     time: changing a species' real types would grant every guest Charge. */
  element(type) {
    const id = String(type || "").toLowerCase().replace(/^roco/, "");
    const key = ({fighting:"fight", flying:"fly", fairy:"cute", steel:"machine",
      psychic:"magic", rock:"light"})[id] || id;
    return /^(normal|grass|fire|water|light|ground|ice|dragon|electric|poison|bug|fight|fly|cute|ghost|dark|machine|magic)$/.test(key)
      ? "roco" + key : null;
  },

  defenders(target) {
    const types = target.getTypes?.() || target.types || target;
    return [...new Set([].concat(types).map(t => this.element(t) || t))];
  },

  /* Native STAB already covers matching names. Bridge a mixed pair once,
     leaving explicit STAB, ability modifiers and the native mode untouched. */
  onModifySTABPriority: 101,
  onModifySTAB(stab, attacker, defender, move) {
    if (!this.__gbRocoEnabled || stab !== 1 || !move?.type) return;
    const element = this.effect.element(move.type);
    if (element && this.effect.defenders(attacker).includes(element)) return 1.5;
  },

  onFoeModifyDamage(damage, attacker, defender, move) {
    if (!defender || !move || !move.type) return;

    const hit = move.moveHitData && move.moveHitData[defender.getSlot()];
    if (!hit || !(hit.typeMod >= 2)) return;
    if (this.__gbRocoEnabled !== true) return;

    return Math.floor((damage * 3) / Math.pow(2, hit.typeMod));
  },

  /* Status damage uses its own element, never the applying move or its user.
     Resolve current defensive types at the time of damage and round just once. */
  statusScale(battle, target, element) {
    if (battle.__gbRocoEnabled !== true) return 1;
    const stage = battle.dex.getEffectiveness(this.element(element) || element, this.defenders(target));
    if (stage >= 2) return 3;
    if (stage === 1) return 1.5;
    if (stage === -1) return 0.5;
    if (stage <= -2) return 0.25;
    return 1;
  },

  statusDamage(battle, target, element, percent, stacks = 1, remainingPercent = 100) {
    if (remainingPercent <= 0) return 0;
    const scale = this.statusScale(battle, target, element);
    return Math.max(1, Math.floor(target.maxhp * percent * stacks * scale * remainingPercent / 10000));
  },

  installBothSides(battle, source) {
    for (const side of battle.sides) {
      if (!side || side.sideConditions.rocochart) continue;
      side.addSideCondition("rocochart", source);
    }
  },

}
