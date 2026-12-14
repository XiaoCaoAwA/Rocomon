{
  name: "Qiushou",

  num: -20261013,
  rating: 4,
  desc: [
    "Qiushou (Roco Kingdom, skill_000199): while this Pokemon is standing on a grassland biome,",
    "its Mechanical-type moves get +50% power.",
    "\"Grass environment\" is read from the world (the #cobblemon:is_grassland biome tag), pushed into",
    "the Showdown realm by the same bridge the battle-system switch uses; the type check accepts both",
    "spellings (rocomachine / steel) so the two systems agree.",
  ],
  shortDesc: "In a grassland biome: Mechanical (and Steel) moves gain +50% power.",
  rocoBattleSide: "both",

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  grassland(battle) {
    if (!battle || !battle.dex) return false;

    const env = battle.dex.conditions.get("rocoenergy");
    const byBiome = !!(env && env.exists && typeof env.rocoGrass === "function" && env.rocoGrass());
    const byField = !!(battle.field && typeof battle.field.isTerrain === "function"
                       && battle.field.isTerrain("grassyterrain"));
    return byBiome || byField;
  },

  onBasePower(basePower, attacker, defender, move) {
    if (!attacker || !move || move.category === "Status") return;
    if (basePower <= 0) return;
    const battle = attacker.battle || this.battle;
    if (!this.effect.grassland(battle)) return;

    const t = String(move.type || "").toLowerCase().replace(/[^a-z0-9]/g, "");

    if (t !== "rocomachine" && t !== "steel") return;
    this.add("-ability", attacker, this.effect.name);
    return this.chainModify(1.5, 1);
  },
}
