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
    const gained = v - pokemon.m.rocoEnergy;
    if (battle.__gbRocoEnabled && gained > 0) {
      /* Count only actual recovery, never initial energy, queued points or overflow. */
      for (const slot of [...(pokemon.moveSlots || []), pokemon.m.rocoWishSlot]) {
        if (slot?.id !== "tangjiaojie") continue;
        const own = slot.rocoSlotState || pokemon.m;
        own.sugarPower = (own.sugarPower || 0) + 15 * gained;
      }
    }
    pokemon.m.rocoEnergy = v;
    this.emit(battle, pokemon);
    return v;
  },

  addEnergy(battle, pokemon, delta, canOvercap) {
    const st=pokemon.volatiles?.rocooptics;
    if (delta>0 && st?.dreamTurn===battle.turn && st.dreamDebt>0) {
      const lost=Math.min(delta,st.dreamDebt);
      delta-=lost;
      st.dreamDebt-=lost;
    }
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

  MODE_MOVES: ["chaoshengbo", "zhengqijinxingqu", "lunban", "bengda", "xiazhu", "sahua", "shashizhen", "toujingshiyan", "chuisan", "youyimanyi", "qugan", "shifei", "binglie",
    "bujiao", "yehuo", "longshouwang", "zhenchi", "mabu", "boshahuan"],

  /* The normal energy packet stays compatible. Only the actor controlling this
     Pokemon receives slot hints and its side's five contribution counters. */
  emitSlots(battle, p, state) {
    if (!battle.__gbRocoEnabled || !p.uuid || !(battle.turn > 0)) return;
    const pending = p.volatiles.twoturnmove;
    const charge = pending && (p.m.rocoLockedSlot || p.moveSlots.find(s =>
      s.id === pending.move && !s.rocoRoll && s.rocoSlotState?.source === pending.rocoSource));
    const allowed = charge && p.m.rocoWishSlot ? p.moveSlots[0] : charge;
    const exp = battle.dex.conditions.get("rocoexpansion");
    const remaining = end => Math.max(0, (end || 0) - battle.turn + 1);
    const hints = p.moveSlots.map(s => {
      const id = s.id, own = s.rocoSlotState || p.m;
      if (id === "jifengwolun") return id + ":auto:" + (own.wings || 0);
      if (p.volatiles.rocoduckdefense?.stunTurn === battle.turn) return id + ":stun:1";
      const insert = id === "longxue" || id === "longshouwang";
      if (allowed && allowed !== s && (!insert || p.m.rocoWishSlot || p.hasAbility(["jidu","youyi"])))
        return id + ":charge:1";
      if (allowed === s && !p.m.rocoWishSlot) return id + ":release:0";
      if (s.disabled) {
        const move = battle.dex.moves.get(id);
        const guard = Math.max(remaining(own.guardCooldown?.[id]),
          move.rocoDefend && p.m.rocoDefendCd ? remaining(p.m.rocoDefendCd + 1) : 0);
        if (guard) return id + ":guard:" + guard;
        if (id === "rumeng" && remaining(own.dreamCD)) return id + ":cooldown:" + remaining(own.dreamCD);
        if (exp.offType?.(battle,p,move)) return id + ":prison:" + remaining(p.volatiles.rocooptics?.prisonUntil);
        if (["jieyong","qunian","fuxie"].includes(id)) return id + ":empty:0";
        if (this.getMoveEnergyPayment(battle,p,move,s) > this.getEnergy(battle,p))
          return id + (id === "pianju" || id === "xujiapochan" ? ":hp:0" : ":energy:0");
        return id + ":unavailable:0";
      }
      return id + (allowed && insert ? ":insert:0" : "::0");
    });
    const bag = p.side.sideConditions.fengxianmark?.fx || {};
    const values = ["lifesteal","power","poison","cost","combo"].map(key => bag[key] || 0);
    const fields = [p.getSlot(),p.uuid,battle.turn,hints.join(","),values.join(",")];
    const sent = state.slotHints || (state.slotHints = {});
    const signature = fields.join("|");
    if (sent[fields[0]] === signature) return;
    sent[fields[0]] = signature;
    battle.add("-rocoslots", ...fields);
  },

  emit(battle, pokemon, force) {
    if (!pokemon || !pokemon.isActive) return;
    const state = pokemon.side.sideConditions.rocoenergy;
    if (!state) return;
    this.emitSlots(battle, pokemon, state);
    const costs = pokemon.moveSlots
      .filter((s) => s && s.id)
      .map((s) => `${s.id}:${this.getMoveEnergyPayment(battle, pokemon, battle.dex.moves.get(s.id), s)}`)
      .join(",");
    const fields = [this.getEnergy(battle, pokemon), this.getMaxEnergy(battle, pokemon), this.getPending(pokemon), costs];
    const modes = this.MODE_MOVES.filter(id => pokemon.moveSlots.some(s => s?.id === id));
    if (modes.length) fields.push(battle.turn, pokemon.uuid,
      modes.map(id => id + ":" + (pokemon.m.rocoModes?.[id] === true ? 1 : 0)).join(","));
    const tag = `${pokemon.fullname}|${fields.join("|")}`;
    state.sent = state.sent || {};
    if (!force && state.sent[pokemon.fullname] === tag) return;
    state.sent[pokemon.fullname] = tag;
    battle.add("-rocoenergy", pokemon, ...fields);
  },

  noteFirstTurn(battle, pokemon) {
    if (battle.turn > 0 && pokemon.isActive && pokemon.m.rocoDebutTurn == null && this.rocoOn(battle)) {
      pokemon.m.rocoDebutTurn = battle.turn;
    }
  },

  isBurstTurn(battle, pokemon) {
    return this.rocoOn(battle) && pokemon?.isActive &&
      pokemon.m.rocoDebutTurn === battle.turn && !pokemon.m.rocoLeftField;
  },

  burstReduction(battle, pokemon, move) {
    return move.rocoBurst && this.isBurstTurn(battle, pokemon) ? move.rocoBurst : 0;
  },

  /* A state belongs to one repeated original or to one temporary draw.
     Callers enumerating the row must pass the slot. */
  stateFor(p, move, slot) {
    if (slot) return slot.rocoSlotState;
    if (move?.rocoRoll !== undefined || move?.rocoSlotState) return move.rocoSlotState;
    if (!p?.moveSlots || !move) return;
    let found;
    for (const s of p.moveSlots) {
      if (s?.id !== move.id) continue;
      const state = s.rocoSlotState;
      if (!state || found) return;
      found = state;
    }
    return found;
  },

  getMoveEnergyCost(battle, pokemon, move, slot, target) {
    if (!move || move.id === "jueneng") return 0;
    if (move.id === "monengbao") return this.getEnergy(battle, pokemon);
    const roco = this.isRocoMove(move);
    let base = roco ? this.rocoMoveCost(move) : this.nativeMoveCost(move);
    if (move.id === "yuanling") {
      /* Before choosing a target, leave the move available if any foe is
         affordable. Re-price against the actual target at execution. */
      const foes = target?.hp && target.side !== pokemon.side ? [target] : pokemon.side.foe.active.filter(p => p?.hp);
      base = foes.length ? Math.max(0, Math.min(...foes.map(p => this.getEnergy(battle,p))) - 3) : 0;
    }

    const roll = this.stateFor(pokemon, move, slot);
    const rise = (roll || pokemon?.m)?.fxRise?.[move.id] || 0;
    return this.applyCostMods(battle, pokemon, move, base + rise, roco, roll);
  },

  getMoveEnergyPayment(battle, pokemon, move, slot, target) {
    const pending = pokemon && pokemon.volatiles && pokemon.volatiles.twoturnmove;
    if (move && pending && pending.move === move.id &&
        pending.rocoSource === this.stateFor(pokemon,move,slot)?.source) return 0;
    return this.getMoveEnergyCost(battle, pokemon, move, slot, target);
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

  applyCostMods(battle, pokemon, move, cost, roco, roll) {
    const own = roll || pokemon.m;
    if (move.id === "yanmaibenghui") return 4;
    if (move.id === "buzhuozu") return 1;
    const rules = battle.dex.conditions.get("rocoacademy");
    let c = roco && rules.price ? rules.price(battle,pokemon,move,cost,roll) : cost;
    if (roco && move.id === "qingxi") c -= rules.debuffLayers(battle, pokemon);
    if (roco && battle.__gbRocoEnabled) {
      const burst=battle.dex.conditions.get("rocoexpansion").burst?.(battle,pokemon,move) || [];
      if (move.id==="leibao" && this.isBurstTurn(battle,pokemon)) c+=burst.length;
      c-=burst.reduce((n,b)=>n+b.discount,0);
    }
    const wet = pokemon.side.sideConditions && pokemon.side.sideConditions.wetmark;
    if (wet) c -= battle.__gbRocoEnabled ? wet.stacks || 1 : 1;
    const buildup = battle.__gbRocoEnabled && move.category !== "Status" && pokemon.side.sideConditions?.buildupmark;
    if (buildup) c += buildup.stacks || 1;
    const st = pokemon.volatiles?.rocooptics;
    const targeted = st?.snowTax?.[roll?.source || move.id] || 0;
    const permanentCost=pokemon.m.permanentStats?.cost || 0;
    c += (st?.surcharge || 0) + targeted + Math.max(0,-permanentCost);
    if (move.id === "wuweizhixin") c += own.fearlessCost || 0;
    if (move.category !== "Status") {
      c += st?.attackTax || 0;
      /* Inspect the live move, since a temporary slot may roll a status
         skill one turn and an attack the next. */
      for (const entry of st?.timedCost || [])
        if (entry.attackOnly && entry.until >= battle.turn) c += entry.amount;
    }
    if (move.id === "yinghua" && pokemon.lastMove && pokemon.lastMove.category !== "Status") c -= 2;
    if (move.id === "bianzhishou") c -= Math.floor((pokemon.maxhp - pokemon.hp) * 10 / pokemon.maxhp);
    if (pokemon.moveSlots?.some(s => s.id === "zhouchengzhicheng")) {
      const bearing = battle.dex.conditions.get("rocomachinery").adjacent(pokemon, "zhouchengzhicheng", move.id, roll);
      if (bearing) c = Math.max(0, c - 1 - (bearing.rocoBearing || 0));
    }
    const rain = move.rocoRainDiscount && ["rocorain", "raindance", "primordialsea"].includes(pokemon.effectiveWeather());
    const discount = Math.max(0,permanentCost) + this.burstReduction(battle, pokemon, move) + (st?.discount || 0) + (pokemon.m.snowDiscount || 0)
      + ((move.id === "chaoshengbo" || move.id === "longshouwang") && !pokemon.m.rocoModes?.[move.id] ? 1 : 0)
      + (roll?.discount || 0)
      + (st?.nextDiscount || 0) + (rain ? move.rocoRainDiscount : 0)
      + (own.rocoCostDiscounts?.[move.id] || 0);
    if (discount) c = Math.max(0, c - discount);

    const ab = pokemon.ability && battle.dex.abilities.get(pokemon.ability);
    const beforeAbility = c;
    if (ab && ab.exists && ab.rocoModifyMoveCost) c = ab.rocoModifyMoveCost(battle, pokemon, move, c);
    const abilitySurcharge = c > beforeAbility;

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

    /* Explicit surcharges can exceed current energy capacity. The request
       must keep the actual price, even when no skill points can pay for it. */
    if ((roco && typeof move.rocoEnergy === "number") || st?.timedCost || move.id === "wuweizhixin" || targeted || st?.surcharge || buildup || (wet && battle.__gbRocoEnabled) || abilitySurcharge || sc?.freezecharge?.plus) {
      return Math.max(0, c);
    }
    if (move.id === "bianzhishou" || (st?.attackTax && move.category !== "Status")) {
      return Math.min(this.getMaxEnergy(battle, pokemon), Math.max(0, c));
    }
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

  rocoFor(pokemon, battle = pokemon?.battle) {
    if (!this.rocoOn(battle)) return false;
    const original = battle?.__gbModeEffects?.speciesTypes?.[pokemon?.baseSpecies?.id] || pokemon?.baseSpecies?.types;
    return original?.some(t => /^roco[a-z]+$/i.test(t)) || this.rocoMon(pokemon);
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
    if (!this.rocoFor(pokemon, battle)) return;
    const slot = () => ({
      move: "Jueneng", id: "jueneng", pp: 9999, maxpp: 9999, target: "self",
      disabled: false, disabledSource: "", used: false,
    });
    if (!pokemon.moveSlots.some(s => s?.id === "jueneng")) pokemon.moveSlots.push(slot());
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
      if (battle.__gbRocoEnabled && p.isActive && p.m.expansionEntry==null)
        battle.dex.conditions.get("rocoexpansion").enter?.(battle,p,this.effect);
    }
  },

  onModifyPriority(priority,pokemon) {
    if (this.__gbRocoEnabled) return priority+(pokemon.m.permanentStats?.priority || 0);
  },

  onBasePowerPriority: 20,
  onBasePower(power, user, target, move) {
    if (!this.__gbRocoEnabled || !power || move.category === "Status") return;
    const machine = this.dex.conditions.get("rocomachinery");
    const bonus = (user.m.snowPower || 0) + (user.m.eagerPower || 0) + (user.m.rocoEchoPower || 0) + (machine.power ? machine.power(user, move.id, move.rocoSlotState) : 0);
    const bursts=this.dex.conditions.get("rocoexpansion").burst?.(this,user,move) || [];
    /* A debut attack already receives the active Charge Mark directly. */
    const ownCharge=user.side.sideConditions.chargemark && this.effect.isBurstTurn(this,user);
    const inherited=bursts.reduce((n,b)=>n+(b.chargeMark && ownCharge ? 0 : b.power),0)+(move.id==="leibao" && this.effect.isBurstTurn(this,user) ? bursts.length*10 : 0);
    const permanentPower=10*(user.m.permanentStats?.power || 0);
    const extra = move.id === "xiapi" ? Math.max(0, bonus) + Math.max(0, inherited) + Math.max(0,permanentPower) : 0;
    const adjusted = power + bonus + inherited + extra + permanentPower + (move.id === "nuanyang" ? (move.rocoSlotState || user.m).sunBonus || 0 : 0);
    move.rocoImpactPower=adjusted;
    if (move.academyDouble) return adjusted * 2;
    if (power !== adjusted) return adjusted;
  },

  /* The bundled engine raises ModifyDamage on the user, not the move. */
  onModifyDamage(damage,user,target,move) {
    if (!this.__gbRocoEnabled || !move?.rocoDamageMultiplier) return;
    const factor = move.rocoDamageMultiplier.call(this,user,target,move);
    if (factor !== 1) return Math.floor(damage * factor);
  },

  onHeal(amount,pokemon) {
    if (this.__gbRocoEnabled && amount > 0) pokemon.m.academyHealed = (pokemon.m.academyHealed || 0) + amount;
  },

  onAfterBoost(boost,p,source) {
    if (!this.__gbRocoEnabled || !source?.m || p.side === source.side) return;
    const n = Object.values(boost).filter(x => x < 0).length;
    if (n) source.m.appliedDebuffs = (source.m.appliedDebuffs || 0) + n;
  },

  onDamagingHit(damage, target, source, move) {
    if (this.__gbRocoEnabled && source && source.side !== target.side)
      this.dex.conditions.get("rocoacademy").received(this,target,move,damage);
    if (!this.__gbRocoEnabled || !(damage > 0) || !target.hp || source?.side === target.side ||
        !target.moveSlots.some(s => s.id === "jiaolun") || move?.effectType !== "Move" ||
        !(move.moveHitData?.[target.getSlot()]?.typeMod < 0)) return;
    const hits = move.rocoWinch || (move.rocoWinch = {});
    if (hits[target.getSlot()]) return;
    hits[target.getSlot()] = true;
    for (const slot of target.moveSlots) {
      if (slot.id !== "jiaolun") continue;
      const own = slot.rocoSlotState || target.m;
      const discount = own.rocoCostDiscounts || (own.rocoCostDiscounts = {});
      discount.jiaolun = (discount.jiaolun || 0) + 1;
    }
    this.effect.emit(this, target);
  },

  onSwitchIn(pokemon) {
    const battle = pokemon.battle;
    if (battle.turn > 0 && this.effect.rocoOn(battle)) {
      pokemon.side.rocoSwitchTurn = battle.turn;
      pokemon.m.rocoEntryTurn = battle.turn;
      battle.dex.conditions.get("rocoacademy").enter(battle,pokemon);
    }
    if (battle.__gbRocoEnabled) battle.dex.conditions.get("rocoexpansion").enter?.(battle,pokemon,this.effect);
    this.effect.takeOverStatus(battle, pokemon);
    this.effect.applyScripts(battle, pokemon);
    this.effect.ensureJueneng(battle, pokemon);
    if (battle.__gbRocoEnabled) battle.dex.conditions.get("rocoborrow").indexDuplicates?.(pokemon);
    this.effect.emit(battle, pokemon, true);
    if (!this.effect.rocoOn(battle) || !pokemon.hp || pokemon.m.rocoSwiftSwitch !== battle.turn) return;
    delete pokemon.m.rocoSwiftSwitch;
    const available = this.effect.getEnergy(battle, pokemon) + this.effect.getPending(pokemon);
    for (const slot of pokemon.moveSlots.slice(0, 4)) {
      const skill = slot && battle.dex.moves.get(slot.id);
      if (!battle.dex.conditions.get("rocoacademy").swift(battle,skill) || this.effect.getMoveEnergyPayment(battle, pokemon, skill, slot) > available) continue;
      battle.add("-rocolog", pokemon.getSlot(), "xunjie", "trigger", 1, 1);
      const move = battle.dex.getActiveMove(slot.id);
      move.rocoSlotIndex = pokemon.moveSlots.indexOf(slot);
      move.rocoSlotState = slot.rocoSlotState;
      battle.queue.insertChoice({choice: "move", order: 104, pokemon, moveid: slot.id, move}, true);
      break;
    }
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
    this.effect.noteFirstTurn(battle, pokemon);
    const have = this.effect.getEnergy(battle, pokemon);
    for (const slot of pokemon.moveSlots) {
      if (!slot || slot.id === "jueneng") continue;
      if (battle.dex.conditions.get("rocoexpansion").blocked?.(battle,pokemon,slot,this.effect) ?? this.effect.getMoveEnergyPayment(battle,pokemon,battle.dex.moves.get(slot.id),slot)>have) {
        if (!slot.disabled) {
          slot.disabled = true;
          slot.disabledSource = this.effect.name;
        }
      }
    }
  },

  /* Sleep, stun, interruption and other action checks must run before payment. */
  onBeforeMovePriority: -10,
  onBeforeMove(pokemon, target, move) {
    if (!move) return;
    const battle = pokemon.battle;
    if (!this.effect.rocoOn(battle) && (move.id === "jueneng" || move.rocoBattleSide === "roco")) return false;
    this.effect.installBothSides(battle, pokemon);

    if (!this.effect.rocoOn()) return;
    this.effect.refillPP(pokemon);
    this.effect.flushPending(battle, pokemon);
    if (move.id === "jifengwolun" && !move.rocoAuto) return false;
    /* Wish activation has its own earlier cost. Impact still requires a live cast. */
    if (move.id === "yuanlichongji" && (!pokemon.m.rocoWishSlot || !target?.hp || target.faintQueued)) return false;
    let pending = pokemon.volatiles.twoturnmove;
    if (move.id === "jueneng") {
      if (pending?.rocoSource) pokemon.removeVolatile("twoturnmove");
      return;
    }
    if (battle.dex.conditions.get("rocoexpansion").offType?.(battle,pokemon,move)) {
      battle.add("cant",pokemon,"move: Huadiweilao",move);
      return false;
    }
    let cost = move.rocoReplay ? 0 : this.effect.getMoveEnergyPayment(battle, pokemon, move, undefined, target);
    const have = this.effect.getEnergy(battle, pokemon);
    /* Menu pricing only checks eligibility. Apply devolution once the user
       can afford the cast, and charge full price if a form change fails. */
    if (move.rocoCuteDiscount && have >= cost) {
      const cute = battle.dex.conditions.get("menghua");
      if (cute.canGain(battle,pokemon) && !cute.gain(battle,pokemon,move) && !move.rocoReplay) {
        move.rocoCuteFailed = true;
        cost = this.effect.getMoveEnergyPayment(battle,pokemon,move,undefined,target);
      }
    }
    if (have < cost) {
      const hp=battle.dex.conditions.get("rocoexpansion").healthPrice?.(pokemon,move.id,cost-have) ?? Infinity;
      if (hp>=pokemon.hp) return false;
      battle.directDamage(hp,pokemon,pokemon,move);
      if (!pokemon.hp || pokemon.faintQueued) return false;
    }
    /* Supersede a borrowed charge only once the replacement is payable.
       Even an identical move drawn by another slot must not release it. */
    if (pending && (pending.rocoSource || move.rocoSlotState) &&
        (pending.move !== move.id || pending.rocoSource !== move.rocoSlotState?.source)) {
      pokemon.removeVolatile("twoturnmove");
      pending = undefined;
    }
    if (pending?.move==="yuanlidaji") move.retaliatePower=pending.retaliatePower;
    const st=pokemon.volatiles.rocooptics;
    if (move.id==="hualongdianjing" && (move.rocoRoll || pokemon.m).chargeCount>=2) move.instantCharge=true;
    if (st?.instantCharge && !pending) {
      if (move.flags?.charge) move.instantCharge=true;
      delete st.instantCharge;
    }
    /* A one-use discount expires before BasePower. Pass the current cast's
       paid cost on its active move, never on the cached move template. */
    if (pokemon.volatiles.twoturnmove?.move !== move.id) move.rocoPaidCost = cost;
    if (pokemon.volatiles.rocooptics?.nextDiscount && pokemon.volatiles.twoturnmove?.move !== move.id) {
      delete pokemon.volatiles.rocooptics.nextDiscount;
    }
    pokemon.m.academySpent = (pokemon.m.academySpent || 0) + cost;
    if (move.flags?.charge && !move.instantCharge && !pokemon.volatiles.twoturnmove) pokemon.m.chargeCount = (pokemon.m.chargeCount || 0) + 1;
    if (move.category !== "Status" && (!move.flags?.charge || move.instantCharge || pending)) {
      if (pokemon.m.doubleNextAttack) {
        move.academyDouble = true;
        delete pokemon.m.doubleNextAttack;
      }
      if (st && (st.nextFactor || st.reshenNormal || st.reshenResponse)) {
        /* Both warm-ups share the original attack. Add +100% and +300%
           once each. Tempering retains its independent best-factor rule. */
        const warmup = 1 + (st.reshenNormal ? 1 : 0) + (st.reshenResponse ? 3 : 0);
        move.rocoNextFactor = Math.max(st.nextFactor || 1, warmup);
        delete st.nextFactor;
        delete st.reshenNormal;
        delete st.reshenResponse;
      }
      if (st?.regroup) {
        move.rocoRegroup = st.regroup;
        delete st.regroup;
      }
      if (st?.ignoreResistance) {
        const existing = move.onEffectiveness;
        move.onEffectiveness = function(mod, target, type, hit) {
          const actual = existing?.call(this, mod, target, type, hit);
          return Math.max(0, typeof actual === "number" ? actual : mod);
        };
        delete st.ignoreResistance;
      }
    }
    this.effect.setEnergy(battle, pokemon, have - cost);
    const discount = this.effect.burstReduction(battle, pokemon, move);
    if (discount) battle.add("-rocoburst", move.id, discount, cost);
    if (move.rocoBurstPower && this.effect.isBurstTurn(battle, pokemon)) {
      battle.add("-rocoburst", move.id, move.rocoBurstPower, move.basePower);
    }
  },

  onSwitchOut(pokemon) {
    delete pokemon.m.rocoModes;
    delete pokemon.m.doubleNextAttack;
    if (this.effect.rocoOn(pokemon.battle)) pokemon.m.exits = (pokemon.m.exits || 0) + 1;
    delete pokemon.m.rocoFeatherExit;
    delete pokemon.m.rocoTricks;
    delete pokemon.m.rocoTrickNotices;
    if (this.effect.rocoOn(pokemon.battle)) pokemon.m.rocoLeftField = true;
  },

  onAfterMove(pokemon, target, move) {
    this.effect.refillPP(pokemon);
    if (!this.effect.rocoOn(pokemon.battle) || !move || move.isExternal || !move.type) return;
    if (move.id === "struggle") return;
    /* Charging and releasing count as one use for Overexposure. */
    if (move.flags?.charge && pokemon.volatiles.twoturnmove?.move === move.id && pokemon.volatiles[move.id]) return;
    /* Charge counts as a status action, but never as a use of an equipped move. */
    if (move.category === "Status" && !move.rocoDefend) pokemon.m.rocoStatusTurn = pokemon.battle.turn;
    if (move.id === "jueneng") {
      pokemon.m.usedChargeButton = true;
      return;
    }
    if (move.category !== "Status" && pokemon.volatiles.rocooptics?.nextPower) {
      delete pokemon.volatiles.rocooptics.nextPower;
    }
    const battle = pokemon.battle;
    if (this.effect.MODE_MOVES.includes(move.id)) pokemon.m.rocoChoiceUses = (pokemon.m.rocoChoiceUses || 0) + 1;
    battle.dex.conditions.get("rocoacademy").after(battle,pokemon,target,move,this.effect);
    battle.dex.conditions.get("rocoexpansion").after?.(battle,pokemon,target,move,this.effect);
    battle.dex.conditions.get("rocoborrow").afterMove(battle, pokemon, move);
    if (/^rococute$/i.test(move.type)) {
      battle.rocoCuteTurns = [...new Set([...(battle.rocoCuteTurns || []).filter(t => t >= battle.turn - 1), battle.turn])];
    }
    if (pokemon.m.overloadReady) battle.dex.conditions.get("rocomachinery").repeat(battle, pokemon, target, move, this.effect);
    if (move.id === "chongzhuang" && !move.rocoRoll)
      (move.rocoSlotState || pokemon.m).rocoCollisionTurn = battle.turn;
    if (move.id !== "xunenghongji" && /^(roco)?normal$/i.test(move.type) &&
        pokemon.baseMoveSlots.some(s => s.id === "xunenghongji")) {
      for (const slot of pokemon.baseMoveSlots) {
        if (slot.id !== "xunenghongji") continue;
        const own = slot.rocoSlotState || pokemon.m;
        const discounts = own.rocoCostDiscounts || (own.rocoCostDiscounts = {});
        discounts.xunenghongji = (discounts.xunenghongji || 0) + 2;
      }
      this.effect.emit(battle, pokemon);
    }
    if (move.id === "guopu" || String(move.type).toLowerCase().replace(/^roco/, "") === "light") return;
    for (const slot of [...pokemon.moveSlots, pokemon.m.rocoWishSlot]) {
      if (slot?.id !== "guopu") continue;
      const own = slot.rocoSlotState || pokemon.m;
      own.rocoExposureCount = (own.rocoExposureCount || 0) + 1;
    }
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

  onSideResidualOrder: 20,
  onSideResidual(side) {
    const battle = side.battle;
    if (this.effect.rocoOn(battle)) {
      for (const p of side.pokemon) {
        /* The extra cast expires after one round, even on Charge, a stun or a switch. */
        if (p.m.overloadReady || p.m.overloadNext) {
          p.m.overloadReady = p.isActive && p.hp && p.m.overloadTurn === battle.turn + 1 ? p.m.overloadNext : 0;
          delete p.m.overloadNext;
          delete p.m.overloadTurn;
        }
        battle.dex.conditions.get("rocoacademy").endTurn(battle,p);
        battle.dex.conditions.get("rocoexpansion").end?.(battle,p,this.effect);
        for (const own of [p.m, ...p.baseMoveSlots.map(s => s.rocoSlotState)]) {
          if (own?.rocoCollisionTurn !== battle.turn) continue;
          delete own.rocoCollisionTurn;
          const discounts = own.rocoCostDiscounts || (own.rocoCostDiscounts = {});
          discounts.chongzhuang = (discounts.chongzhuang || 0) + 1;
          this.effect.emit(battle, p);
        }
      }
    }
    for (const p of side.active) {
      if (!p || !p.hp) continue;
      if (battle.__gbRocoEnabled) {
        if (p.m.rocoReenter === battle.turn) battle.dex.conditions.get("rocomachinery").returnToField(battle, p);
      }
      this.effect.flushPending(battle, p);
      if (p.m.rocoFeatherExit === battle.turn && this.effect.rocoOn(battle)) {
        delete p.m.rocoFeatherExit;
        if (battle.canSwitch(side)) p.forceSwitchFlag = true;
      }
    }
  },
}
