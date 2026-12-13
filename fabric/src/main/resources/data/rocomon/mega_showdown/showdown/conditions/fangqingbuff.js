{
  name: "Fangqing Buff",
  effectType: "SideCondition",
  markKind: "buff",
  markPolarity: "positive",
  markArt: "fangqingbuff",
  markSlotBound: true,
  markStacksField: "fangqingStacks",
  markPermanent: true,
  onSideStart() {},
  onBasePower(basePower, pokemon, target, move) {
    const stacks = pokemon && pokemon.m && pokemon.m.fangqingStacks || 0;
    if (stacks > 0 && move && String(move.type).toLowerCase() === "rocolight") return this.chainModify(1 + stacks / 10);
  }
}
