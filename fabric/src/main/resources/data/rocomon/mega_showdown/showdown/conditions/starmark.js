{
  name: "Star Mark",

  markPolarity: "negative",
  markKind: "mark",
  markMaxStacks: 99,

  starMarkPercent: 5,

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
    const previous = this.effectState.stacks || 0;
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, 0);
    if (this.__gbRocoEnabled) this.dex.conditions.get("rocoacademy").applied(side,source,sourceEffect,this.effect.id,this.effectState.stacks - previous);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
  },

  onSideRestart(side, source, sourceEffect) {

    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (this.effectState.stacks >= this.effect.markMaxStacks) return false;
    const previous = this.effectState.stacks || 0;
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, this.effectState.stacks);
    if (this.__gbRocoEnabled) this.dex.conditions.get("rocoacademy").applied(side,source,sourceEffect,this.effect.id,this.effectState.stacks - previous);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
    return true;
  },

  /* Hit still fires when the target's shield reduces the attack to zero.
     Only an opposing attack can passively detonate the team's mark. */
  onHitPriority: -19,
  onHit(target, source, move) {
    if (!target || !source || source.side === target.side || !move || move.category === "Status") return;
    if (this.__gbRocoEnabled) {
      if (this.dex.conditions.get("rocochart").element(move.type) === "rocomagic") return;
    } else if (!target.hp || String(move.type).toLowerCase() === "rocomagic") return;
    this.effect.trigger(this,target,source);
  },

  trigger(battle, target, source) {
    const state = target.side.sideConditions.starmark;
    if (!state?.stacks) return;
    const stacks = state.stacks;
    if (battle.__gbRocoEnabled) battle.dex.conditions.get("rocobattlelog").trigger(target.side, this.id);
    /* Spend once on the first hit, including a blocked hit or a direct KO. */
    state.stacks = 0;
    if (target.hp && target.m.rocoPollution?.turn !== battle.turn) {
      const chart = battle.dex.conditions.get("rocochart");
      const shield = battle.__gbRocoEnabled ? target.volatiles.rocoshield : null;
      const left = Math.round(100 * Math.max(0, Math.min(1, shield?.left ?? 1)));
      const damage = chart.statusDamage(battle,target,"rocomagic",this.starMarkPercent,stacks,left);
      if (damage) battle.damage(damage,target,source || null,this);
      else if (shield?.absorb) {
        const absorbed = chart.statusDamage(battle,target,"rocomagic",this.starMarkPercent,stacks);
        battle.heal(absorbed,target,target,battle.dex.moves.get("wuweizhixin"));
      }
    }
    target.side.removeSideCondition(this.id);
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
