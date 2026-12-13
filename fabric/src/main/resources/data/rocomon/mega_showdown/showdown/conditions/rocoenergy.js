{
  name: "Roco Energy",

  effectType: "SideCondition",

  ENERGY_MAX: 10,

  COST_MIN: 1,
  COST_MAX: 8,

  POWER_TIERS: [[35, 1], [55, 2], [70, 3], [85, 4], [100, 5], [120, 6]],

  COST_STATUS: 2,
  COST_STATUS_PRIORITY: 3,

  COST_OHKO: 8,
  COST_VARIABLE: 3,
  VARIABLE_POWER: 1,
  OHKO_ACCURACY: 30,

  ACC_MIN: 90,
  ACC_PENALTY: 1,

  SECONDARY_MIN: 30,
  SECONDARY_BONUS: 1,

  NATIVE_BASE: 2,

  NATIVE_POWER_STEPS: [[120, 3], [90, 2], [60, 1]],

  NATIVE_MULTI_TARGET: ["all", "allAdjacent", "allAdjacentFoes", "allies", "allySide", "allyTeam", "foeSide"],
  NATIVE_CHANCE_MIN: 30,

  NATIVE_OHKO_ACCURACY: 30,
  NATIVE_MIN: 1,
  NATIVE_MAX: 8,

  getEnergy(battle, pokemon) {
    if (pokemon.m.rocoEnergy === undefined) {
      pokemon.m.rocoEnergy = this.getMaxEnergy(battle, pokemon);
    }
    return pokemon.m.rocoEnergy;
  },

  getMaxEnergy(battle, pokemon) {
    if (pokemon.m.rocoEnergyMax === undefined) {
      pokemon.m.rocoEnergyMax = this.ENERGY_MAX;
    }
    return pokemon.m.rocoEnergyMax;
  },

  getPending(pokemon) {
    return pokemon.m.rocoPending || 0;
  },

  setEnergy(battle, pokemon, value, canOvercap) {
    const max = this.getMaxEnergy(battle, pokemon);
    const v = canOvercap ? Math.max(0, value) : Math.max(0, Math.min(max, value));
    pokemon.m.rocoEnergy = v;
    this.emit(battle, pokemon);
    return v;
  },

  addEnergy(battle, pokemon, delta, canOvercap) {
    return this.setEnergy(battle, pokemon, this.getEnergy(battle, pokemon) + delta, canOvercap);
  },

  addPending(battle, pokemon, delta) {
    pokemon.m.rocoPending = this.getPending(pokemon) + delta;
    this.emit(battle, pokemon);
  },

  flushPending(battle, pokemon) {
    if (!this.rocoOn(battle)) return;
    const pend = this.getPending(pokemon);
    if (pend <= 0) return;
    pokemon.m.rocoPending = 0;
    this.addEnergy(battle, pokemon, pend);
  },

  emit(battle, pokemon, force) {
    if (!pokemon || !pokemon.isActive) return;
    const state = pokemon.side.sideConditions.rocoenergy;
    if (!state) return;
    const costs = pokemon.moveSlots
      .filter((s) => s && s.id)
      .map((s) => `${s.id}:${this.getMoveEnergyPayment(battle, pokemon, battle.dex.moves.get(s.id))}`)
      .join(",");
    const fields = [this.getEnergy(battle, pokemon), this.getMaxEnergy(battle, pokemon), this.getPending(pokemon), costs];
    const tag = `${pokemon.fullname}|${fields.join("|")}`;
    state.sent = state.sent || {};
    if (!force && state.sent[pokemon.fullname] === tag) return;
    state.sent[pokemon.fullname] = tag;
    battle.add("-rocoenergy", pokemon, ...fields);
  },

  getMoveEnergyCost(battle, pokemon, move) {
    if (!move || move.id === "jueneng") return 0;
    const roco = this.isRocoMove(move);
    const base = roco ? this.rocoMoveCost(move) : this.nativeMoveCost(move);

    const rise = (pokemon && pokemon.m && pokemon.m.fxRise && pokemon.m.fxRise[move.id]) || 0;
    return this.applyCostMods(battle, pokemon, move, base + rise, roco);
  },

  getMoveEnergyPayment(battle, pokemon, move) {
    const pending = pokemon && pokemon.volatiles && pokemon.volatiles.twoturnmove;
    if (move && pending && pending.move === move.id) return 0;
    return this.getMoveEnergyCost(battle, pokemon, move);
  },

  isRocoMove(move) {
    if (!move) return false;
    return typeof move.rocoEnergy === "number" || move.rocoDefend === true ||
      (typeof move.rocoBattleSide === "string" && move.rocoBattleSide.length > 0);
  },

  rocoMoveCost(move) {
    return typeof move.rocoEnergy === "number" ? move.rocoEnergy : this.heuristicCost(move);
  },

  nativeMoveCost(move) {
    if (!move) return this.NATIVE_BASE;
    const status = move.category === "Status";
    const p = move.basePower || 0;
    let c = this.NATIVE_BASE;
    if (!status) {
      for (const s of this.NATIVE_POWER_STEPS) {
        if (p >= s[0]) { c += s[1]; break; }
      }
    }
    if (this.NATIVE_MULTI_TARGET.indexOf(move.target) >= 0) c += 1;
    if (!status && this.bestSecondaryChance(move) >= this.NATIVE_CHANCE_MIN) c += 1;
    if (!status && p <= 1 && this.moveAccuracy(move) <= this.NATIVE_OHKO_ACCURACY) c += 1;
    return this.clampNative(c);
  },

  moveAccuracy(move) {
    if (move.accuracy === true) return 100;
    return typeof move.accuracy === "number" ? move.accuracy : 100;
  },

  heuristicCost(move) {
    if (!move) return this.COST_STATUS;
    if ((move.id || "") === "jueneng") return 0;
    if (move.category === "Status") {
      return (move.priority || 0) > 0 ? this.COST_STATUS_PRIORITY : this.COST_STATUS;
    }
    const p = move.basePower || 0;
    if (p <= this.VARIABLE_POWER) {
      const acc = this.moveAccuracy(move);
      return acc <= this.OHKO_ACCURACY ? this.COST_OHKO : this.COST_VARIABLE;
    }
    let c = this.powerTier(p);
    if (move.accuracy !== true && typeof move.accuracy === "number" && move.accuracy < this.ACC_MIN) {
      c -= this.ACC_PENALTY;
    }
    if (this.bestSecondaryChance(move) >= this.SECONDARY_MIN) c += this.SECONDARY_BONUS;
    return this.clampCost(c);
  },

  powerTier(p) {
    for (const tier of this.POWER_TIERS) {
      if (p <= tier[0]) return tier[1];
    }
    return this.COST_MAX;
  },

  bestSecondaryChance(move) {
    const sec = move.secondary || move.secondaries;
    if (!sec) return 0;
    const list = Array.isArray(sec) ? sec : [sec];
    let best = 0;
    for (const s of list) {
      const chance = s && typeof s.chance === "number" ? s.chance : 0;
      if (chance > best) best = chance;
    }
    return best;
  },

  clampCost(c) {
    return Math.min(this.COST_MAX, Math.max(this.COST_MIN, c));
  },

  clampNative(c) {
    return Math.min(this.NATIVE_MAX, Math.max(this.NATIVE_MIN, c));
  },

  applyCostMods(battle, pokemon, move, cost, roco) {
    let c = cost;
    const wet = pokemon.side.sideConditions && pokemon.side.sideConditions.wetmark;
    if (wet) c -= 1;

    const ab = pokemon.ability && battle.dex.abilities.get(pokemon.ability);
    if (ab && ab.exists && ab.rocoModifyMoveCost) c = ab.rocoModifyMoveCost(battle, pokemon, move, c);

    const sc = pokemon.side.sideConditions;

    let freeFloor = false;
    if (sc) {
      for (const id in sc) {
        const cond = battle.dex.conditions.getByID(id);
        if (cond && cond.exists && cond.rocoModifyMoveCost) {
          const before = c;
          c = cond.rocoModifyMoveCost(battle, pokemon, move, c);
          if (c !== before && cond.rocoCostFloorZero === true) freeFloor = true;
        }
      }
    }
    const weather = battle.field.getWeather();
    if (weather && weather.modifyMoveCost) c = weather.modifyMoveCost(battle, pokemon, move, c);

    if (freeFloor) return Math.min(roco ? this.COST_MAX : this.NATIVE_MAX, Math.max(0, c));
    return c === 0 ? 0 : (roco ? this.clampCost(c) : this.clampNative(c));
  },

  rocoOn(battle) {
    const current = battle || globalThis.__gbRocoBattle;
    if (current && typeof current.__gbRocoEnabled === "boolean") return current.__gbRocoEnabled;
    return false;
  },

  rocoMon(pokemon) {
    if (!pokemon || typeof pokemon.getTypes !== "function") return false;
    return pokemon.getTypes().some((t) => {
      const id = String(t).toLowerCase().replace(/[^a-z0-9]/g, "");
      return id.length > 4 && id.slice(0, 4) === "roco";
    });
  },

  rocoFor(pokemon) {
    return this.rocoOn() && this.rocoMon(pokemon);
  },

  rocoNight() {
    const b = globalThis.__gbRocoBattle;
    return !!b && b.__gbRocoNight === true;
  },

  rocoGrass() {
    const b = globalThis.__gbRocoBattle;
    return !!b && b.__gbRocoGrass === true;
  },

  ensureJueneng(battle, pokemon) {
    if (!pokemon || !pokemon.moveSlots) return;
    if (!this.rocoFor(pokemon)) return;
    if (pokemon.moveSlots.some((s) => s && s.id === "jueneng")) return;
    const slot = () => ({
      move: "Jueneng", id: "jueneng", pp: 9999, maxpp: 9999, target: "self",
      disabled: false, disabledSource: "", used: false,
    });
    pokemon.moveSlots.push(slot());
    if (pokemon.baseMoveSlots && !pokemon.baseMoveSlots.some((s) => s && s.id === "jueneng")) {
      pokemon.baseMoveSlots.push(slot());
    }
  },

  applyScripts(battle, pokemon) {
    if (!pokemon || pokemon.__gbScripts) return;
    const s = battle && battle.dex && battle.dex.data && battle.dex.data.Scripts;
    if (!s || !s.pokemon) return;
    pokemon.__gbScripts = true;
    Object.assign(pokemon, s.pokemon);
  },

  patchRandomizer(battle) {

    if (!battle || battle.__gbRandomizer) return;
    const orig = battle.randomizer;
    if (typeof orig !== "function") return;
    const en = this;
    battle.__gbRandomizer = true;
    battle.randomizer = function (baseDamage) {
      if (en.rocoOn()) return orig.call(this, baseDamage);
      return orig.call(this, baseDamage);
    };
  },

  installBothSides(battle, source) {
    this.patchRandomizer(battle);
    for (const side of battle.sides) {
      if (!side || side.sideConditions.rocoenergy) continue;
      side.addSideCondition("rocoenergy", source);
    }
    for (const side of battle.sides) {
      if (!side) continue;
      for (const p of side.pokemon) {
        this.applyScripts(battle, p);
        this.ensureJueneng(battle, p);
        this.getEnergy(battle, p);
      }

      for (const side of battle.sides) {
        if (!side || !side.active) continue;
        for (const p of side.active) this.takeOverStatus(battle, p);
      }
    }
  },

  onSideStart(side) {

    const battle = side.battle;
    for (const p of side.pokemon) {
      this.effect.applyScripts(battle, p);
      this.effect.ensureJueneng(battle, p);
      this.effect.getEnergy(battle, p);
    }
  },

  onSwitchIn(pokemon) {
    const battle = pokemon.battle;
    this.effect.takeOverStatus(battle, pokemon);
    this.effect.applyScripts(battle, pokemon);
    this.effect.ensureJueneng(battle, pokemon);
    this.effect.emit(battle, pokemon, true);
  },

  statusMark(battle, statusId) {

    if (!this.rocoOn() || !statusId || !battle) return null;
    const GR = battle.dex.conditions.get("rocomarkgrant");
    if (!GR || !GR.exists || typeof GR.markFor !== "function") return null;
    return GR.markFor(statusId);
  },

  takeOverStatus(battle, pokemon) {
    const mark = this.statusMark(battle, pokemon && pokemon.status);
    if (!mark) return;
    pokemon.clearStatus();
    pokemon.side.addSideCondition(mark, pokemon, this);
  },
  onSetStatus(status, target, source, sourceEffect) {

    const mark = this.effect.statusMark(target.battle, status && status.id);
    if (!mark) return;
    target.side.addSideCondition(mark, source || target, this.effect);
    return false;
  },

  onDisableMove(pokemon) {

    if (!this.effect.rocoOn()) return;
    const battle = pokemon.battle;
    const have = this.effect.getEnergy(battle, pokemon);
    for (const slot of pokemon.moveSlots) {
      if (!slot || slot.id === "jueneng") continue;
      if (this.effect.getMoveEnergyPayment(battle, pokemon, battle.dex.moves.get(slot.id)) > have) {
        pokemon.disableMove(slot.id, false, this.effect);
      }
    }
  },

  onBeforeMovePriority: 1,
  onBeforeMove(pokemon, target, move) {
    if (!move) return;
    const battle = pokemon.battle;
    if (!this.effect.rocoOn(battle) && (move.id === "jueneng" || move.rocoBattleSide === "roco")) return false;
    this.effect.installBothSides(battle, pokemon);

    if (!this.effect.rocoOn()) return;
    this.effect.refillPP(pokemon);
    this.effect.flushPending(battle, pokemon);
    if (move.id === "jueneng") return;
    const cost = this.effect.getMoveEnergyPayment(battle, pokemon, move);
    const have = this.effect.getEnergy(battle, pokemon);
    if (have < cost) return false;
    this.effect.setEnergy(battle, pokemon, have - cost);
  },

  refillPP(pokemon) {

    if (!this.rocoOn()) return;
    for (const list of [pokemon.moveSlots, pokemon.baseMoveSlots]) {
      if (!list) continue;
      for (const s of list) {
        if (s && typeof s.maxpp === "number") s.pp = s.maxpp;
      }
    }
  },

  onAfterMove(pokemon) {
    this.effect.refillPP(pokemon);
  },

  onSideResidualOrder: 20,
  onSideResidual(side) {
    const battle = side.battle;
    for (const p of side.active) {
      if (p && p.hp) this.effect.flushPending(battle, p);
    }
  },
}
