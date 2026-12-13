{
  name: "Best Partner",
  num: -20260929,
  rating: 4,
  desc: [
    "最好的伙伴 (Roco Kingdom, skill_000101 / game_id 200191): after this Pokemon damages a target",
    "with a super-effective move, its slot gains Partner Mark (Atk/Def/Spe +20%) and it regains 2 energy.",
    "The mark does not stack; a re-trigger only refreshes it and pays the energy again.",
    "Cobblemon system: the same trigger raises this Pokemon's Attack, Defense and Speed by one stage",
    "each (native boost ladder, +1 stage = x1.5), and repeats for every super-effective hit.",
  ],
  shortDesc: "Roco system: after dealing super-effective damage, gain 2 energy and give this slot Partner Mark (Atk/Def/Spe +20%). Cobblemon system: the same trigger raises own Atk/Def/Spe by one stage each.",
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
    const battle = pokemon && pokemon.battle;
    if (!battle) return true;
    const gateNow = battle.dex.conditions.get("rocoenergy");
    return true;
  },

  onAfterMoveSecondarySelf(source, target, move) {
    if (!source || !target || !move || move.category === "Status") return;
    const hit = target.getMoveHitData(move);

    if (!hit || !(hit.typeMod > 0)) return;

    if (!this.effect.rocoOn(source)) {
      this.boost({ atk: 1, def: 1, spe: 1 }, source, source, this.effect);
      return;
    }

    source.side.addSideCondition("partnermark", source);

    const battle = source.battle || this.battle;
    const energy = battle.dex.conditions.get("rocoenergy");
    if (!energy.exists || !energy.addEnergy) return;

    energy.addEnergy(battle, source, 2);
  },
}
