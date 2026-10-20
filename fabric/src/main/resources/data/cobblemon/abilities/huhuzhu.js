{
  name: "Huhuzhu",
  num: -2026101805,
  rocoBattleSide: "roco",
  rating: 3,
  desc: "For each Ice-type move in this Pokemon's starting moveset, its Ground-type moves gain 10% base power, additively.",
  shortDesc: "Each starting Ice move grants Ground moves +10% power.",
  iceMoveCount(battle, pokemon) {
    const slots = pokemon.baseMoveSlots || pokemon.moveSlots || [];
    return slots.filter(slot => {
      const type = String(battle.dex.moves.get(slot.id).type).toLowerCase();
      return type === "ice" || type === "rocoice";
    }).length;
  },
  onStart(pokemon) {
    if (pokemon.m.huhuzhuIceMoves === undefined) {
      pokemon.m.huhuzhuIceMoves = this.effect.iceMoveCount(this, pokemon);
    }
    if (pokemon.m.huhuzhuIceMoves > 0) {
      this.add("-ability", pokemon, "Huhuzhu");
      pokemon.side.addSideCondition("rocogroundpower", pokemon, this.effect);
    }
  },
  onUpdate(pokemon) {
    if (pokemon.m.huhuzhuIceMoves > 0 && pokemon.hp > 0) {
      pokemon.side.addSideCondition("rocogroundpower", pokemon, this.effect);
    }
  },
  onEnd(pokemon) {
    pokemon.side.removeSideCondition("rocogroundpower");
  },
  onFaint(pokemon) {
    pokemon.side.removeSideCondition("rocogroundpower");
  },
  onBasePower(basePower, source, target, move) {
    if (!move || move.category === "Status") return;
    const type = String(move.type).toLowerCase();
    if (type !== "ground" && type !== "rocoground") return;
    const count = source.m.huhuzhuIceMoves === undefined ? this.effect.iceMoveCount(this, source) : source.m.huhuzhuIceMoves;
    if (count > 0) return this.chainModify(10 + count, 10);
  },
}
