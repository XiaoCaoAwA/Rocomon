{
  name: "Wuyouwulv",

  num: -20261005,
  rating: 3,
  desc: [
    "Carefree (Roco Kingdom, skill_000094): this Pokemon's 萌化 (Menghua) stacks are not limited",
    "by the usual 99-stack ceiling. The flag is read by the Menghua condition itself, so any",
    "author can put `menghuaUnbounded: 1` on their own ability and get the same behaviour.",
  ],
  shortDesc: "Menghua stacks gained by this Pokemon are uncapped.",
  rocoBattleSide: "both",
  rocoNativeDesc: true,

  onDamagePriority: -30,
  menghuaUnbounded: 1,
  onDamage(damage, target, source, effect) {
    const roco = target.side && target.side.battle && target.side.battle.__gbRocoSides && target.side.battle.__gbRocoSides[target.side.id] === true;
    if (effect && effect.effectType === "Move" && source && source !== target && damage > 0 && !roco) {
      this.boost({spe: 1}, target, target, this.effect);
      this.boost({atk: -1}, source, target, this.effect);
    }
  },

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },
}
