{
  name: "Devolve",
  rating: 3,
  desc: "The user forces the target to devolve, giving it 1 stack of Menghua. Only Pokemon that can revert a stage are affected. On a wild Pokemon the de-evolution lasts only until the battle ends or the player flees.",
  shortDesc: "Gives the target 1 Menghua stack: reverts it one evolution stage. Wild targets revert at battle end.",

  accuracy: 100,
  basePower: 0,
  category: "Status",
  pp: 10,
  priority: 0,

  rocoEnergy: 2,
  rocoBattleSide: "both",
  flags: { protect: 1, reflectable: 1, mirror: 1 },
  target: "normal",
  type: "Normal",

  onTry(source, target) {

    const cond = this.dex.conditions.get("menghua");
    if (!cond.exists || !cond.huadiePrevo) return false;
    if (!cond.huadiePrevo(this, target)) return false;
  },

  onHit(target, source, move) {
    const cond = this.dex.conditions.get("menghua");
    return cond.huadieApply(this, target) ? undefined : false;
  },
}
