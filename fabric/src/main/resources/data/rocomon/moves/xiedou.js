{
  name: "Xiedou",

  desc: "械斗（洛克王国）：造成物伤，本技能位于1号位时威力+60，传动1。",
  shortDesc: "造成物伤，本技能位于1号位时威力+60，传动1。",

  accuracy: true,
  basePower: 45,
  category: "Physical",
  pp: 15,
  priority: 0,

  rocoEnergy: 1,
  rocoBattleSide: "roco",
  rocoSkill: "skill_000468",

  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocomachine",

  rocoDrive: 1,

  basePowerCallback(pokemon, _target, move) {
    if (move.rocoSlotIndex != null) return move.rocoSlotIndex === 0 ? 105 : 45;
    let n = 0;
    for (const s of pokemon.moveSlots) {
      if (!s || s.id === "jueneng") continue;
      n++;
      if (s.id === move.id) return n === 1 ? 105 : 45;
    }
    return 45;
  },
}
