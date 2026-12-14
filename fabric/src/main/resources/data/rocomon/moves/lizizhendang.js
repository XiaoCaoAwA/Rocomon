{
  name: "Lizizhendang",

  desc: "离子震荡（洛克王国）：造成魔伤，本技能位于3号位时威力+40，传动1。",
  shortDesc: "造成魔伤，本技能位于3号位时威力+40，传动1。",

  accuracy: true,
  basePower: 90,
  category: "Special",
  pp: 15,
  priority: 0,

  rocoEnergy: 3,
  rocoBattleSide: "roco",
  rocoSkill: "skill_000477",

  ignoreImmunity: true,
  flags: { protect: 1 },
  target: "normal",
  type: "rocomachine",

  rocoDrive: 1,

  basePowerCallback(pokemon, _target, move) {
    if (pokemon.battle?.__gbRocoEnabled === false) return 90;
    if (move.rocoSlotIndex != null) return move.rocoSlotIndex === 2 ? 130 : 90;
    if (pokemon.m?.rocoDriveTurn === pokemon.battle?.turn && pokemon.m?.rocoDriveChoices) {
      return pokemon.m.rocoDriveChoices[2] === move.id ? 130 : 90;
    }
    let n = 0;
    for (const s of pokemon.moveSlots) {
      if (!s || s.id === "jueneng") continue;
      n++;
      if (s.id === move.id) return n === 3 ? 130 : 90;
    }
    return 90;
  },
}
