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
      if (!this.movable(dex, id)) continue;
      bag[id] = Math.max(1, side.sideConditions[id].stacks || 1);
      side.removeSideCondition(id);
    }
  },

  restore(dex, owner, side) {
    const bag = owner.m && owner.m.rocoMarks;
    if (!bag) return;
    for (const id in bag) {
      const stacks = bag[id];
      const cond = dex.conditions.getByID(id);
      if (!cond || !cond.exists || !cond.markPolarity || cond.markSlotBound) {
        delete bag[id];
        continue;
      }

      if (side.sideConditions[id]) {
        delete bag[id];
        continue;
      }

      if (this.polarityBusy(dex, cond.markPolarity, side)) continue;
      const fake = { id, name: cond.name, rocoMarkStacks: stacks };
      if (side.addSideCondition(id, owner, fake)) delete bag[id];
    }
  },

  onSwitchInPriority: 100,

  onSwitchIn(target) {
    if (!target || !target.side) return;
    const side = target.side;
    const state = this.effectState;

    if (state.holder && state.holder !== target) this.effect.park(this.dex, state.holder, side);
    state.holder = target;
    this.effect.restore(this.dex, target, side);
  },
}
