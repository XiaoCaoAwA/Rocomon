{
  name: "Roco Crit Zero",

  effectType: "SideCondition",

  installBothSides(battle, source) {

    for (const side of battle.sides) {
      if (side && !side.sideConditions.rococritzero) side.addSideCondition("rococritzero", source);
    }
  },

  onModifyCritRatio() {
    return 0;
  },

  onCriticalHit() {
    return 0;
  },
}
