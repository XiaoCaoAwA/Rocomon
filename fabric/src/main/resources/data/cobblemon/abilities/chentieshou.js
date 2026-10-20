{
  name: "Chentieshou",
  num: -2026101801,
  rocoBattleSide: "both",
  rating: 3.5,
  desc: "While any active opposing Pokemon has a positive stat stage, this Pokemon's Attack and Speed are multiplied by 1.5. Does not stack.",
  shortDesc: "An active foe has a positive stat stage: Attack and Speed x1.5.",

  updateActivation(battle, pokemon) {
    const active = this.hasBoostedFoe(pokemon);
    if (active && !pokemon.abilityState.chentieshouActive) {
      battle.add("-ability", pokemon, "Chentieshou");
    }
    pokemon.abilityState.chentieshouActive = active;
  },

  onStart(pokemon) {
    pokemon.abilityState.chentieshouActive = false;
    this.effect.updateActivation(this, pokemon);
  },

  onUpdate(pokemon) {
    this.effect.updateActivation(this, pokemon);
  },

  hasBoostedFoe(pokemon) {
    return pokemon.foes().some(foe =>
      foe && !foe.fainted && foe.hp > 0 && foe.boosts &&
      Object.keys(foe.boosts).some(stat => foe.boosts[stat] > 0)
    );
  },

  onModifyAtk(atk, pokemon) {
    if (this.effect.hasBoostedFoe(pokemon)) return this.chainModify(3, 2);
  },

  onModifySpe(spe, pokemon) {
    if (this.effect.hasBoostedFoe(pokemon)) return this.chainModify(3, 2);
  },
}
