{
  name: "Dujiaoshou",
  num: -2026101804,
  rocoBattleSide: "both",
  rating: 3.5,
  desc: "This Pokemon's damaging moves of a type it does not currently have gain 25% base power.",
  shortDesc: "Non-STAB moves gain 25% power.",
  onBasePower(basePower, source, target, move) {
    if (!move || move.category === "Status" || source.hasType(move.type)) return;
    return this.chainModify(5, 4);
  },
  onAfterMoveSecondarySelf(source, target, move) {
    if (!move || move.category === "Status" || source.hasType(move.type) || !(source.lastDamage > 0)) return;
    this.add("-ability", source, "Dujiaoshou");
  },
}
