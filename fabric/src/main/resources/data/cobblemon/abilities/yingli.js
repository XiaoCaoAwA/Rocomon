{
  name: "Yingli",
  num: -2026101803,
  rocoBattleSide: "both",
  rating: 4,
  desc: "Opposing Pokemon switching in after the opening turn are inflicted with regular poison, subject to normal status immunities.",
  shortDesc: "Poisons incoming opponents after battle opening. Not toxic poison.",
  onFoeSwitchIn(target) {
    const source = this.effectState.target;
    if (this.turn <= 0 || !source || !source.hp || !source.isActive || source.isAlly(target)) return;
    if (target.status || !target.hp) return;
    if (target.trySetStatus("psn", source, this.effect)) {
      this.add("-ability", source, "Yingli");
    }
  },
}
