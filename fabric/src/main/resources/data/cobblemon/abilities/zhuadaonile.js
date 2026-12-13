{
  name: "ZhuaDaoNiLe",

  num: -20261012,
  rating: 3,
  desc: [
    "Zhua Dao Ni Le (Roco Kingdom, skill_000219): when this Pokemon enters the battle, the foe's",
    "side gains 2 stacks of Freeze Mark; and whenever this Pokemon makes the foe gain Freeze Mark,",
    "that side also gains +1 energy cost on every move until the battle ends. Immunity, stack math",
    "and the roco-play gate all live in the mark itself, so an ice-type foe (or a Cobblemon-mode",
    "battle, where no Roco mark lands at all) simply never sees any of it.",
  ],
  shortDesc: "自己入场时敌方获得2层冻结，使敌方获得冻结时，也会使其获得全技能能耗+1。",
  rocoBattleSide: "both",

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  onSwitchIn(pokemon) {
    pokemon.side.foe.addSideCondition("freezemark", pokemon, { rocoMarkStacks: 2 });
  },

  rocoMarkLanded(handler, foeSide, source, markId) {
    if (markId !== "freezemark" || !foeSide) return;
    foeSide.addSideCondition("freezecharge", source);
  },
}
