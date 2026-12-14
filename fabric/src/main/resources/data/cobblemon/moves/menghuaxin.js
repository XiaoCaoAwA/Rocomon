{
  name: "Menghuaxin",
  desc: "使用后获得1层萌化。",
  shortDesc: "使用后获得1层萌化。",
  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 10,
  priority: 0,
  rocoEnergy: 2,
  rocoBattleSide: "both",
  ignoreImmunity: true,
  target: "self",
  type: "rococute",
  onHit(source) {
    const battle = source.side && source.side.battle;
    if (!battle) return;
    const cond = battle.dex.conditions.get("menghua");
    if (!cond || !cond.exists) return;
    if (battle.__gbRocoEnabled) return cond.gain(battle, source, this.effect);
    const side = source.side;
    if (!side.sideConditions.menghua) {
      side.addSideCondition("menghua", source, this.effect || cond);
    } else {
      const data = side.sideConditions.menghua;
      data.stacks = (data.stacks || 0) + 1;
      battle.add("-sidestart", side, cond.name, data.stacks);
    }
  },
}
