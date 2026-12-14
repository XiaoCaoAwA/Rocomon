{
  name: "Best Partner",
  num: -20260929,
  rating: 4,
  desc: [
    "最好的伙伴 (Roco Kingdom, skill_000101 / game_id 200191): after this Pokemon damages a target",
    "with a super-effective move, it gains 20% Atk/Def/Spe until it leaves the field and regains 2 energy.",
    "Each activation adds one stack (up to 99). Energy is still restored at the cap.",
    "Cobblemon system: the same trigger raises this Pokemon's Attack, Defense and Speed by one stage",
    "each (native boost ladder, +1 stage = x1.5), and repeats for every super-effective hit.",
  ],
  shortDesc: "Roco system: after dealing super-effective damage, gain 2 energy and +20% Atk/Def/Spe per stack (up to 99 stacks, lost on switching out). Cobblemon system: the same trigger raises own Atk/Def/Spe by one stage each.",
  rocoBattleSide: "both",
  rocoNativeDesc: true,

  flags: {
    failroleplay: 1,
    noreceiver: 1,
    noentrain: 1,
    notrace: 1,
    failskillswap: 1,
  },

  rocoOn(pokemon) {
    return pokemon?.battle?.__gbRocoEnabled !== false;
  },

  onAfterMoveSecondarySelf(source, target, move) {
    if (!source || !target || !move || move.category === "Status") return;
    const hit = target.getMoveHitData(move);

    if (!hit || !(hit.typeMod > 0) || !(move.totalDamage > 0)) return;

    if (!this.effect.rocoOn(source)) {
      this.boost({ atk: 1, def: 1, spe: 1 }, source, source, this.effect);
      return;
    }

    /* The bonus belongs to this deployment. Every qualifying hit still restores energy. */
    source.addVolatile("partnermark", source, this.effect);

    const battle = source.battle || this.battle;
    const energy = battle.dex.conditions.get("rocoenergy");
    if (!energy.exists || !energy.addEnergy) return;

    energy.addEnergy(battle, source, 2);
  },
}
