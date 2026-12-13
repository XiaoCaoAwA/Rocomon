{
  name: "Roco Shield",

  onSourceModifyDamage(damage, source, target, move) {
    const left = this.effectState.left;
    if (typeof left !== "number") return;
    return this.chainModify(left);
  },
}
