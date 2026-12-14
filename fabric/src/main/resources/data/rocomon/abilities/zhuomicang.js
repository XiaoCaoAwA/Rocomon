{
  name: "Zhuomicang",

  num: -20261010,
  rating: 3,
  desc: "Each Freeze application, including a blizzard, adds 1 to all the foe's move costs. Switching out clears this penalty. Freeze stacks persist on switching out. Only new Freeze applications raise costs again.",
  shortDesc: "每使敌方获得一次冻结（含暴风雪），该精灵全技能能耗+1。下场清除加费，保留冻结。再次上场时，只有新增冻结才会重新加费。",
  rocoBattleSide: "both",
  rocoNativeDesc: true,

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  rocoMarkLanded(handler, foeSide, source, markId, effect) {
    if (!handler.__gbRocoEnabled || markId !== "freezemark" || effect?.rocoMarkRestore || !foeSide ||
        !source?.hp || source.side === foeSide || source.ignoringAbility?.()) return;
    const optics = handler.dex.conditions.get("rocooptics");
    const freeze = handler.dex.conditions.get("freezemark");
    const recipient = effect?.rocoWeather ? null : handler.activeTarget;
    const targets = recipient && foeSide.active.includes(recipient) ? [recipient] : foeSide.active;
    for (const target of targets) {
      if (!target?.hp || freeze.isImmunePokemon(target)) continue;
      optics.raiseCost(handler, target, source, this, 1);
    }
  },

  onSourceAfterSetStatus(status, target, source) {
    if (this.__gbRocoEnabled || !target || !status || status.id !== "frz") return;

    this.add("-ability", source, "特性发动了");
    this.boost({ spe: -1 }, target, source, this.effect, true);
  },
}
