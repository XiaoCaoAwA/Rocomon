{
  name: "Immortal Wait",

  effectType: "SideCondition",

  onSideStart(side) {
    this.add("-sidestart", side, this.effect.name);
  },

  onSideResidualOrder: 100,
  onSideResidual(side) {
    const pending = this.effectState.pending;
    if (!pending || !pending.length) {
      side.removeSideCondition(this.effect.id);
      return;
    }
    for (const entry of pending.slice()) {
      if (this.turn < entry.dueTurn) continue;
      pending.splice(pending.indexOf(entry), 1);

      this.effect.reviveForImmortal.call(this, entry.mon);
    }
    if (!pending.length) side.removeSideCondition(this.effect.id);
  },

  reviveForImmortal(mon) {
    const side = mon.side;
    if (!mon.fainted) return;
    side.pokemonLeft++;
    if (mon.position < side.active.length) {
      this.queue.addChoice({ choice: "instaswitch", pokemon: mon, target: mon });
    }
    mon.fainted = false;
    mon.faintQueued = false;
    mon.subFainted = false;
    mon.status = "";
    mon.hp = 1;
    mon.sethp(mon.maxhp);
    this.add("-heal", mon, mon.getHealth, "[from] ability: Immortal");
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
