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
        if (battle.turn && act.pokemon.volatiles?.rocoduckdefense?.stunTurn === battle.turn) continue;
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
    if (!want || (move.rocoDarkCounter && !pokemon.m?.rocoModes?.[move.id])) return false;
    if (move.id === "chuiyan" && !pokemon.volatiles?.twoturnmove) return false;
    const foe = this.declaredMove(battle, pokemon);
    return !!foe && this.classify(foe) === want;
  },

  resolveResponse(battle, source, move) {
    if (!this.succeeded(battle, source, move)) return false;
    if (battle.__gbRocoEnabled === true && !move.rocoResponseLogged) {
      move.rocoResponseLogged = true;
      if (source?.m) {
        this.recordResponse(battle, source);
        for (const [key,id,n] of [["rocoSkillPower","nengliangren",90],["rocoMoveCombo","dieshi",2]]) {
          for (const slot of source.moveSlots || []) {
            if (slot.id !== id) continue;
            const own = slot.rocoSlotState || source.m;
            const table = own[key] || (own[key] = {});
            table[id] = (table[id] || 0) + n;
            if (!slot.rocoRoll && key === "rocoSkillPower") {
              const report = own.academyPower || (own.academyPower = {});
              report[id] = (report[id] || 0) + n;
            }
          }
        }
      }
      battle.add("-rocoresponse", move.id, move.rocoCounter);
    }
    return true;
  },

  recordResponse(battle, source) {
    if (!source?.moveSlots || !source.m) return;
    source.m.lastResponse = battle.turn;
    source.m.responseCount = (source.m.responseCount || 0) + 1;
    let changed = false;
    for (const slot of [...source.moveSlots, source.m.rocoWishSlot]) {
      if (slot?.id !== "qichendantian") continue;
      const own = slot.rocoSlotState || source.m;
      own.qichenDiscount = (own.qichenDiscount || 0) + 3;
      changed = true;
    }
    if (changed) battle.dex.conditions.get("rocoenergy").emit(battle, source);
  },

  protect(battle, source, move, percent = move.rocoReduce) {
    if (percent > 0) {
      source.addVolatile("rocoshield", source, move);
      const shield = source.volatiles.rocoshield;
      if (shield) shield.left = Math.max(0, 100 - percent) / 100;
    }
    return this.resolveResponse(battle, source, move);
  },

  /* Use the defender's attack, the opponent's defense and the actual
     Fighting type matchup. No second action, energy payment or onHit. */
  strike(battle, source, target, move, power) {
    if (!target?.hp || !(power > 0)) return;
    const hit = {...move, category:"Physical", basePower:power, moveHitData:{}, hit:1};
    const damage = battle.actions.getDamage(source, target, hit);
    if (damage > 0) battle.damage(damage, target, source, hit);
  },

  guardDelay(slot, pokemon) {
    const own = slot.rocoSlotState || pokemon.m;
    return own.guardCooldown?.[slot.id] || 0;
  },

  installBothSides(battle, source) {
    for (const side of battle.sides) {
      if (side && !side.sideConditions.rococounter) side.addSideCondition("rococounter", source);
    }
  },

  onSideStart(side) {

  },

  onBasePowerPriority: -90,
  onBasePower(power, source, target, move) {
    if (move?.rocoNextFactor && power > 0) return power * move.rocoNextFactor;
  },

  /* Damage is already reduced by the target's shield. Only the extra
     packet is subject to the Magic matchup. */
  onDamagingHit(damage, target, source, move) {
    if (!move?.rocoRegroup || !(damage > 0) || !target.hp || source.side === target.side) return;
    const scale = this.dex.conditions.get("rocochart").statusScale(this, target, "rocomagic");
    const extra = Math.max(1, Math.floor(damage * move.rocoRegroup * scale / 100));
    this.damage(extra, target, source, this.dex.moves.get("chongzu"));
  },

  onAfterMove(pokemon, target, move) {
    if (!move?.rocoDefend) return;
    const turn = pokemon.battle.turn;
    if (move.id === "bilei" && move.rocoResponseLogged) {
      delete pokemon.m.rocoDefendCd;
      for (const slot of pokemon.moveSlots) {
        if (this.effect.guardDelay(slot, pokemon) > turn)
          (slot.rocoSlotState || pokemon.m).guardCooldown[slot.id]--;
      }
    } else {
      pokemon.m.rocoDefendCd = turn + (move.extraGuardDelay || 0);
      if (move.extraGuardDelay > 0)
        this.add("-rocolog", pokemon.getSlot(), "pofang", "gain", 0, move.extraGuardDelay);
    }
  },

  onDisableMove(pokemon) {
    const cd = pokemon.m && pokemon.m.rocoDefendCd;
    const turn = pokemon.battle.turn;
    for (const slot of pokemon.moveSlots) {
      if (!slot || !slot.id) continue;
      if ((cd && turn <= cd + 1 && pokemon.battle.dex.moves.get(slot.id).rocoDefend) ||
          this.effect.guardDelay(slot, pokemon) >= turn && turn > 0) {
        slot.disabled = true;
        slot.disabledSource = this.effect.name;
      }
    }
  },

  onSideResidualOrder: 100,
  onSideResidual(side) {
    for (const pokemon of side.active) {
      const shield = pokemon?.volatiles.rocoshield;
      if (shield && !(shield.throughTurn > this.turn)) pokemon.removeVolatile("rocoshield");
    }
  },
}
