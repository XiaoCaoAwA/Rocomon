{
  name: "Zhuomicang",

  num: -20261010,
  rating: 3,
  desc: [
    "Zhuo Mi Cang (Roco Kingdom, skill_000039): whenever this Pokemon makes the foe gain Freeze",
    "Mark, that foe's side gains +1 energy cost on every move, one step per successful application,",
    "until the battle ends. Dispelling the freeze or switching the foe does not take the surcharge",
    "away. The price is paid through rocoenergy's own cost chain, so caps and every other",
    "discount/upcharge (湿润印记 / 天气 / 奉献 / 冻结算价) keep applying on top of it.",
  ],
  shortDesc: "每使敌方获得一次冻结，敌方阵营全技能能耗 +1，持续到本场战斗结束。",
  rocoBattleSide: "both",
  rocoNativeDesc: true,

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  rocoMarkLanded(handler, foeSide, source, markId) {
    if (markId !== "freezemark" || !foeSide) return;

    foeSide.addSideCondition("freezecharge", source);
  },

  onSourceAfterSetStatus(status, target, source) {
    if (!target || !status || status.id !== "frz") return;

    this.add("-ability", source, "特性发动了");
    this.boost({ spe: -1 }, target, source, this.effect, true);
  },
}
