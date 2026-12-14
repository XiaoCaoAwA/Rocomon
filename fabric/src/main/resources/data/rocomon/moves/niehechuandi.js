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
    const on = [0, 2].includes(move.rocoSlotIndex ?? source.moveSlots.findIndex(s => s.id === move.id));
    const st = this.dex.conditions.get("rocooptics").state(source, source, move);
    if (st) this.dex.conditions.get("rocooptics").addLayers(st, "speed", 30);
    if (on) this.boost({atk: 8}, source, source, move);
  },
}
