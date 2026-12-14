{
  name: "Roco Counter",

  effectType: "SideCondition",

  TIERS: ["status", "attack", "defend"],

  FIRST_MOVE_BONUS: 1000,

  classify(move) {
    if (!move || !move.exists) return null;
    if (move.rocoDefend) return "defend";
    return move.category === "Status" ? "status" : "attack";
  },

  declaredMove(battle, pokemon) {
    for (const foe of battle.sides) {
      if (foe === pokemon.side) continue;
      const acts = [...(battle.queue && battle.queue.list ? battle.queue.list : []),
                    ...(foe.choice.actions || [])];
      for (const act of acts) {
        if (!act || act.choice !== "move" || !act.pokemon) continue;
        if (act.pokemon.side !== foe) continue;
        if (!act.pokemon.isActive || !act.pokemon.hp) continue;
        const id = act.moveid || (act.move && (act.move.id || act.move));
        if (!id) continue;
        const mv = battle.dex.moves.get(id);
        if (mv.exists) return mv;
      }
    }
    return null;
  },

  succeeded(battle, pokemon, move) {
    const want = move && move.rocoCounter;
    if (!want) return false;
    const foe = this.declaredMove(battle, pokemon);
    return !!foe && this.classify(foe) === want;
  },

  resolveResponse(battle, source, move) {
    if (!this.succeeded(battle, source, move)) return false;
    if (battle.__gbRocoEnabled === true && !move.rocoResponseLogged) {
      move.rocoResponseLogged = true;
      battle.add("-rocoresponse", move.id, move.rocoCounter);
    }
    return true;
  },

  installBothSides(battle, source) {
    for (const side of battle.sides) {
      if (side && !side.sideConditions.rococounter) side.addSideCondition("rococounter", source);
    }
  },

  onSideStart(side) {

  },

  onAfterMove(pokemon, target, move) {
    if (move && move.rocoDefend) pokemon.m.rocoDefendCd = pokemon.battle.turn;
  },

  onDisableMove(pokemon) {
    const cd = pokemon.m && pokemon.m.rocoDefendCd;
    if (!cd || pokemon.battle.turn > cd + 1) return;
    for (const slot of pokemon.moveSlots) {
      if (!slot || !slot.id) continue;
      if (pokemon.battle.dex.moves.get(slot.id).rocoDefend) {
        pokemon.disableMove(slot.id, false, this.effect);
      }
    }
  },

  onSideResidualOrder: 100,
  onSideResidual(side) {
    for (const pokemon of side.active) {
      if (pokemon && pokemon.volatiles.rocoshield) pokemon.removeVolatile("rocoshield");
    }
  },
}
