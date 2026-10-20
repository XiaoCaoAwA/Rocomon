{
  switchIn(pokemon, position, sourceEffect, isDrag) {
    const battle = this.battle;
    const gate = battle.dex.conditions.get("rocosystemgate");
    if (gate.exists) {
      gate.install(battle);
      return gate.withBattle(battle, () => Object.getPrototypeOf(this).switchIn.call(this, pokemon, position, sourceEffect, isDrag));
    }
    return Object.getPrototypeOf(this).switchIn.call(this, pokemon, position, sourceEffect, isDrag);
  },
}
