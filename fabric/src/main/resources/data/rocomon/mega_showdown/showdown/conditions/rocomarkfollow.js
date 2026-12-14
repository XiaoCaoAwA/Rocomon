{
  name: "Roco Mark Follow",

  effectType: "SideCondition",

  installBothSides(battle, source) {
    for (const side of battle.sides) {
      if (!side || side.sideConditions.rocomarkfollow) continue;
      side.addSideCondition("rocomarkfollow", source);
      const state = side.sideConditions.rocomarkfollow;
      if (state && !state.holder) state.holder = side.active[0];
    }
  },

  movable(dex, id) {
    if (id === "rocomarkfollow") return false;
    const cond = dex.conditions.getByID(id);
    return !!(cond && cond.exists && cond.markPolarity && !cond.markSlotBound);
  },

  polarityBusy(dex, polarity, side) {
    for (const id in side.sideConditions) {
      if (id === "rocomarkfollow") continue;
      const other = dex.conditions.getByID(id);
      if (other && other.markKind === "mark" && other.markPolarity === polarity) return true;
    }
    return false;
  },

  park(dex, owner, side) {
    if (!owner.m) owner.m = {};
    const bag = owner.m.rocoMarks || (owner.m.rocoMarks = {});
    for (const id in side.sideConditions) {
      /* A real mark belongs to the team. Its original state (including
         source, layers and duration) stays on the side across switches. */
      if (!this.movable(dex, id)) continue;
      const roco = side.battle.__gbRocoEnabled;
      if (roco && dex.conditions.getByID(id).markKind === "mark") continue;
      if (roco && (id === "burnmark" || id === "poisonmark")) delete bag[id];
      else bag[id] = Math.max(1, side.sideConditions[id].stacks || 1);
      side.removeSideCondition(id);
      if (side.__gbEffects) delete side.__gbEffects[id];
    }
  },

  restore(dex, owner, side) {
    const bag = owner.m && owner.m.rocoMarks;
    if (!bag) return;
    for (const id in bag) {
      const stacks = bag[id];
      const cond = dex.conditions.getByID(id);
      if (!cond || !cond.exists || !cond.markPolarity || cond.markSlotBound ||
          side.battle.__gbRocoEnabled && (cond.markKind === "mark" || id === "burnmark" || id === "poisonmark")) {
        delete bag[id];
        continue;
      }

      if (side.sideConditions[id]) {
        delete bag[id];
        continue;
      }

      if (cond.markKind === "mark" && this.polarityBusy(dex, cond.markPolarity, side)) continue;
      const fake = { id, name: cond.name, rocoMarkStacks: stacks, rocoMarkRestore: true };
      if (side.addSideCondition(id, owner, fake)) {
        if (side.__gbEffects) side.__gbEffects[id] = side.sideConditions[id].stacks;
        delete bag[id];
      }
    }
  },

  /* Return to field runs a switch cycle with the same object. It must
     drop burn, poison and seed too, without deleting its frozen layers. */
  onSwitchOut(target) {
    if (!this.__gbRocoEnabled || !target?.side) return;
    /* A faster switch normally clears poison. Keep a one-turn, per-position
       record for Huaisi, never the team's persistent toxic mark. */
    const departed = this.effectState.departed || (this.effectState.departed = {});
    const stacks = target.side.sideConditions.poisonmark?.stacks || 0;
    departed[target.position] = {turn:this.turn,owner:target,stacks};
    delete target.m.rocoPoisonEntry;
    if (target.volatiles.rocoseed) target.removeVolatile("rocoseed");
    if (this.effectState.holder === target) {
      this.effect.park(this.dex,target,target.side);
      this.effectState.holder = null;
    }
  },

  onSwitchInPriority: 100,

  onSwitchIn(target) {
    if (!target || !target.side) return;
    const side = target.side;
    const state = this.effectState;
    if (this.__gbRocoEnabled) {
      const old = state.departed?.[target.position];
      if (old) delete state.departed[target.position];
      delete target.m.rocoPoisonEntry;
      if (old?.turn === this.turn && old.owner !== target && old.stacks > 0) {
        target.m.rocoPoisonEntry = {turn:this.turn,stacks:old.stacks};
      }
    }
    if (this.__gbRocoEnabled && side.active.length > 1 && target.m.rocoMenghua) {
      const mh = this.dex.conditions.get("menghua");
      mh.applyStacks(this, side, {}, target, {rocoMarkRestore:true, rocoMarkStacks:target.m.rocoMenghua});
    }

    if (state.holder && state.holder !== target) this.effect.park(this.dex, state.holder, side);
    state.holder = target;
    this.effect.restore(this.dex, target, side);
  },
}
