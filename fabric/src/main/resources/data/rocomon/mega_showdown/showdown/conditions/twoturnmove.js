{
  name: "twoturnmove",
  duration: 2,
  onStart(attacker, defender, effect) {
    this.effectState.move = effect.id;
    if (this.__gbRocoEnabled && effect.rocoSlotState) {
      this.effectState.rocoSource = effect.rocoSlotState.source;
      if (effect.rocoRoll) this.effectState.rocoStarted = this.turn;
    }
    attacker.addVolatile(effect.id);
    let moveTargetLoc = attacker.lastMoveTargetLoc;
    if (effect.sourceEffect && this.dex.moves.get(effect.id).target !== "self") {
      if (defender.fainted) defender = this.sample(attacker.foes(true));
      moveTargetLoc = attacker.getLocOf(defender);
    }
    attacker.volatiles[effect.id].targetLoc = moveTargetLoc;
    this.attrLastMove("[still]");
    this.runEvent("PrepareHit", attacker, defender, effect);
  },
  onEnd(target) {
    target.removeVolatile(this.effectState.move);
    const state = target.side.sideConditions.rocoyouyi;
    if (state && state.source === target) target.side.removeSideCondition("rocoyouyi");
  },
  onLockMove(pokemon) {
    if (pokemon.hasAbility(["jidu", "youyi"])) return;
    return this.effectState.move;
  },
  onMoveAborted(pokemon) {
    pokemon.removeVolatile("twoturnmove");
  },
}
