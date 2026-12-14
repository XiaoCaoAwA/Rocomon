{
  name: "Roco Chart",

  effectType: "SideCondition",

  onFoeModifyDamage(damage, attacker, defender, move) {
    if (!defender || !move || !move.type) return;

    const hit = move.moveHitData && move.moveHitData[defender.getSlot()];
    if (!hit || !(hit.typeMod >= 2)) return;
    if (this.__gbRocoEnabled !== true) return;

    return Math.floor((damage * 3) / Math.pow(2, hit.typeMod));
  },

  installBothSides(battle, source) {
    for (const side of battle.sides) {
      if (!side || side.sideConditions.rocochart) continue;
      side.addSideCondition("rocochart", source);
    }
  },

}
