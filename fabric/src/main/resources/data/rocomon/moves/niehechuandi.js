{
  name: "Niehechuandi",

  desc: "啮合传递（洛克王国）：自己获得速度+30，本技能位于1号或3号位时额外获得物攻+80%，传动1。",
  shortDesc: "自己获得速度+30，本技能位于1号或3号位时额外获得物攻+80%，传动1。",

  accuracy: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,

  rocoEnergy: 1,
  rocoBattleSide: "roco",
  rocoSkill: "skill_000483",

  ignoreImmunity: true,
  flags: {},
  target: "self",
  type: "rocomachine",

  rocoDrive: 1,

  onHit(target, source, move) {
    let n = 0, on = false;
    for (const s of source.moveSlots) {
      if (!s || s.id === "jueneng") continue;
      n++;
      if (s.id === move.id) { on = n === 1 || n === 3; break; }
    }
    this.boost({spe: 3}, source, source, move);
    if (on) this.boost({atk: 8}, source, source, move);
  },
}
