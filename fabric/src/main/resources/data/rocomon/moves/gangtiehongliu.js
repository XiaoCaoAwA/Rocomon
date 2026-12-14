{
  name: "Gangtiehongliu",

  desc: "钢铁洪流（洛克王国）：造成物伤，本技能位于1号位时威力+90，传动2。",
  shortDesc: "造成物伤，本技能位于1号位时威力+90，传动2。",

  accuracy: true,
  basePower: 70,
  category: "Physical",
  pp: 15,
  priority: 0,

  rocoEnergy: 3,
  rocoBattleSide: "roco",
  rocoSkill: "skill_000471",

  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocomachine",

  rocoDrive: 2,

  basePowerCallback(pokemon, _target, move) {
    if (move.rocoSlotIndex != null) return move.rocoSlotIndex === 0 ? 160 : 70;
    let n = 0;
    for (const s of pokemon.moveSlots) {
      if (!s || s.id === "jueneng") continue;
      n++;
      if (s.id === move.id) return n === 1 ? 160 : 70;
    }
    return 70;
  },
}
