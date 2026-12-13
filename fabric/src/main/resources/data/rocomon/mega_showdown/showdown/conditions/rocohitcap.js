{
  name: "Roco Hit Cap",

  effectType: "SideCondition",

  capAccuracy(battle, accuracy, move) {
    const en = battle.dex && battle.dex.conditions.get("rocoenergy");
    if (en && typeof en.rocoOn === "function" && !en.rocoOn()) return;
    if (!move || typeof move.accuracy !== "number" || move.accuracy <= 0) return;

    if (battle.event) battle.event.modifier = 1;
    return move.accuracy;
  },

  onModifyAccuracy(accuracy, target, source, move) {
    return this.effect.capAccuracy(this, accuracy, move);
  },
  onModifyAccuracyPriority: -100,

  onFoeModifyAccuracy(accuracy, target, source, move) {
    return this.effect.capAccuracy(this, accuracy, move);
  },
  onFoeModifyAccuracyPriority: -100,

  installBothSides(battle, source) {
    for (const side of battle.sides) {
      if (!side || side.sideConditions.rocohitcap) continue;
      side.addSideCondition("rocohitcap", source);
    }
  },

}
