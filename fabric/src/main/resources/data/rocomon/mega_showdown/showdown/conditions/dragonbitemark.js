{
  name: "Dragonbite Mark",

  markPolarity: "positive",
  markKind: "mark",
  markMaxStacks: 99,
  markWikiId: "830066",

  markStackTotal(sourceEffect, current) {
    const cap = this.markMaxStacks || 99;
    const want = (sourceEffect && sourceEffect.rocoMarkStacks) || this.markTakeoverStacks || 1;
    return Math.min(cap, (current || 0) + want);
  },

  onSideStart(side, source, sourceEffect) {

    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (this.effect.markKind === "mark") {
      for (const id in side.sideConditions) {
        const other = this.dex.conditions.getByID(id);
        if (other.id !== this.effect.id && other.markKind === "mark"
            && other.markPolarity === this.effect.markPolarity) side.removeSideCondition(other.id);
      }
    }
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, 0);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
  },

  onSideRestart(side, source, sourceEffect) {

    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (this.effectState.stacks >= this.effect.markMaxStacks) return false;
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, this.effectState.stacks);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
    return true;
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },

  onAfterMove(pokemon, target, move) {
    const m = move || pokemon.lastMove;
    if (!m) return;
    const battle = pokemon.battle || this.battle;
    const cond = battle.dex.conditions.get("rocoenergy");
    const cost = cond.exists && cond.getMoveEnergyCost ? cond.getMoveEnergyCost(battle, pokemon, m) : 3;
    if (m.category !== "Status" && cost === 3) this.effectState.awakened = true;
  },

  onModifyAtk(atk) {
    if (this.effectState.awakened) return this.chainModify(1.4);
  },

  onModifySpA(spa) {
    if (this.effectState.awakened) return this.chainModify(1.4);
  },
}
