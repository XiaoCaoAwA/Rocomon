{

  runEffectiveness(move) {
    const battle = this.battle;
    const chart = battle.__gbRocoEnabled && battle.dex.conditions.get("rocochart");
    const element = chart?.element?.(move.type);
    if (!element) return Object.getPrototypeOf(this).runEffectiveness.call(this, move);
    let total = 0;
    for (const type of chart.defenders(this)) {
      let mod = battle.dex.getEffectiveness(element, type);
      /* Retain per-type move and ability hooks, including Chongji's counter. */
      mod = battle.singleEvent("Effectiveness", move, null, this, type, move, mod);
      total += battle.runEvent("Effectiveness", this, type, move, mod);
    }
    return total;
  },

  runImmunity(type, message) {
    const battle = this.battle;
    const chart = battle.__gbRocoEnabled && battle.dex.conditions.get("rocochart");
    const element = chart?.element?.(type);
    if (!element) return Object.getPrototypeOf(this).runImmunity.call(this, type, message);
    if (this.fainted) return false;
    /* Check the Roco type chart before damage, without suppressing Levitate. */
    const check = battle.runEvent("NegateImmunity", this, type);
    const grounded = type === "Ground" ? this.isGrounded(true) : true;
    if (grounded && (!check || battle.dex.getImmunity(element, chart.defenders(this)))) return true;
    if (message) {
      if (grounded === null) battle.add("-immune", this, "[from] ability: Levitate");
      else battle.add("-immune", this);
    }
    return false;
  },

  hasType(type) {
    /* Custom Dex types may be named Rocofire, RocoFire or rocofire.
       Vanilla names and battles must keep their native matching rules. */
    const input = Array.isArray(type) ? type : [type];
    if (!this.battle.__gbRocoEnabled || !input.some(t => /^roco/i.test(t))) {
      return Object.getPrototypeOf(this).hasType.call(this, type);
    }
    const own = this.getTypes();
    return input.some(t => own.includes(t) ||
      /^roco/i.test(t) && own.some(u => u.toLowerCase() === t.toLowerCase()));
  },

  deductPP(move, amount, target) {
    /* A refracted Charge pays the energy cost of Toushe but has no equipped Toushe slot. */
    if (move?.rocoReplay && this.battle.__gbRocoEnabled) return 1;
    if (move?.rocoRefractedCharge && this.battle.__gbRocoEnabled) move = "jueneng";
    return Object.getPrototypeOf(this).deductPP.call(this, move, amount, target);
  },

  getLockedMove() {
    const lock = Object.getPrototypeOf(this).getLockedMove.call(this);
    if (this.battle.__gbRocoEnabled && this.battle.requestState==="move" && lock && this.volatiles.twoturnmove?.move===lock &&
        this.moveSlots.some(s=>s.id==="longxue" || s.id==="longshouwang")) return null;
    const borrowed = this.m.rocoLockedSlot;
    if (this.battle.__gbRocoEnabled && this.battle.requestState === "move" &&
        this.m.rocoWishSlot && borrowed && lock === borrowed.id &&
        this.volatiles.twoturnmove?.move === lock) return null;
    return lock;
  },

  getMoves(lockedMove, restrictData) {
    /* The native locked request collapses to one tile. Keep the actual row
       and Charge anchor. Use the same restrictions for server validation. */
    const pending = this.volatiles.twoturnmove?.move;
    if (this.battle.__gbRocoEnabled && this.battle.requestState === "move" && pending) {
      const release = this.m.rocoLockedSlot?.id === pending ? this.m.rocoLockedSlot : null;
      const wish = release && this.m.rocoWishSlot;
      const weave=!this.hasAbility(["jidu","youyi"]) && this.moveSlots.some(s=>s.id==="longxue" || s.id==="longshouwang");
      if (weave || wish || lockedMove === pending && (release || this.moveSlots.some(s => s.id === "jueneng"))) {
        const allowed = wish ? this.moveSlots[0] : release || this.moveSlots.find(s => s.id === pending &&
          !s.rocoRoll && s.rocoSlotState?.source === this.volatiles.twoturnmove.rocoSource);
        if (allowed) {
          this.trapped = true;
          return this.moveSlots.map(s => ({id:s.id, move:s.move, target:s.target, pp:s.pp,
            maxpp:s.maxpp, disabled:s === allowed ? !!(wish && s.disabled) : !weave || !!wish || !!s.disabled || !["longxue","longshouwang"].includes(s.id)}));
        }
      }
    }
    return Object.getPrototypeOf(this).getMoves.call(this, lockedMove, restrictData);
  },

  getMoveRequestData() {
    const battle = this.battle;
    const gate = battle.dex.conditions.get("rocosystemgate");
    if (gate.exists) gate.install(battle);
    const cond = battle.dex.conditions.get("rocoenergy");
    if (cond.exists && cond.installBothSides) {
      cond.installBothSides(battle, this);
      if (this.activeTurns > 0 && cond.noteFirstTurn) cond.noteFirstTurn(battle, this);
    }
    const crit = battle.dex.conditions.get("rococritzero");
    if (crit.exists && crit.installBothSides) crit.installBothSides(battle, this);

    const wx = battle.dex.conditions.get("rocoweather");
    if (wx.exists && wx.installBothSides) wx.installBothSides(battle, this);

    const ct = battle.dex.conditions.get("rococounter");
    if (ct.exists && ct.installBothSides) ct.installBothSides(battle, this);

    const gn = battle.dex.conditions.get("rocogain");
    if (gn.exists && gn.installBothSides) gn.installBothSides(battle, this);

    const tc = battle.dex.conditions.get("rocochart");
    if (tc.exists && tc.installBothSides) tc.installBothSides(battle, this);

    const hc = battle.dex.conditions.get("rocohitcap");
    if (hc.exists && hc.installBothSides) hc.installBothSides(battle, this);

    const mf = battle.dex.conditions.get("rocomarkfollow");
    if (mf.exists && mf.installBothSides) mf.installBothSides(battle, this);

    const nv = battle.dex.conditions.get("roconative");
    if (cond.exists && cond.rocoOn(battle) && nv.exists && nv.applyDisk) nv.applyDisk(battle, this);
    if (cond.exists && cond.ensureJueneng) cond.ensureJueneng(battle, this);
    const drive = battle.dex.conditions.get("rocodrive");
    if (drive.exists && drive.prepare) drive.prepare(battle, this);
    const borrow = battle.dex.conditions.get("rocoborrow");
    if (borrow.exists && borrow.prepare) borrow.prepare(battle, this);
    /* Drive, Blind Twist and temporary skills can change the payable cost after
       DisableMove. Refresh only energy restrictions; preserve all other locks. */
    if (battle.__gbRocoEnabled && cond.getMoveEnergyPayment && battle.requestState === "move") {
      const charge = this.volatiles.twoturnmove;
      if (charge && battle.dex.conditions.get("rocoexpansion").offType?.(battle,this,battle.dex.moves.get(charge.move))) {
        /* Don't leave a locked, forbidden charge as the only selectable action. */
        this.removeVolatile("twoturnmove");
        delete this.m.rocoLockedSlot;
      }
      for (const slot of this.moveSlots) {
        if (slot.id === "jueneng" || (slot.disabled && slot.disabledSource !== cond.name)) continue;
        slot.disabled = battle.dex.conditions.get("rocoexpansion").blocked?.(battle,this,slot,cond) ?? cond.getMoveEnergyPayment(battle,this,battle.dex.moves.get(slot.id),slot)>cond.getEnergy(battle,this);
        slot.disabledSource = slot.disabled ? cond.name : "";
      }
    }

    if (gate.exists) gate.emitMarks(battle);
    if (cond.exists && cond.emit) cond.emit(battle, this, true);
    if (cond.exists && cond.rocoOn(battle)) cond.refillPP(this);
    else {
      this.moveSlots = this.moveSlots.filter(s => s && s.id !== "jueneng");
      this.baseMoveSlots = this.baseMoveSlots.filter(s => s && s.id !== "jueneng");
    }
    const request = Object.getPrototypeOf(this).getMoveRequestData.call(this);
    if (battle.__gbRocoEnabled && battle.requestState === "move" && this.m.rocoDriveTurn === battle.turn) {
      /* Keep the requested order even if another effect shuffles slots after
         a choice is committed. Charge is a separate button in the UI. */
      this.m.rocoDriveChoices = request.moves.filter(s => s.id !== "jueneng").map(s => s.id);
    }
    return request;
  },

  ignoringItem() {
    const energy = this.battle.dex.conditions.get("rocoenergy");
    if (energy.exists && energy.rocoOn(this.battle)) return true;
    return Object.getPrototypeOf(this).ignoringItem.call(this);
  },

  getCappedBoost(boosts) {
    const en = this.battle && this.battle.dex && this.battle.dex.conditions.get("rocoenergy");
    if (!en || typeof en.rocoOn !== "function" || en.rocoOn(this.battle)) {
      delete boosts.accuracy;
      delete boosts.evasion;
      const capped = {};
      const rest = {};
      for (const name in boosts) {
        const b = boosts[name];
        if (!b) continue;
        if (name !== "atk" && name !== "def" && name !== "spa" && name !== "spd" && name !== "spe") {
          rest[name] = b;
          continue;
        }
        const cur = this.boosts[name] || 0;
        capped[name] = Math.max(-99, Math.min(99, cur + b)) - cur;
      }
      const orig = Object.getPrototypeOf(this).getCappedBoost.call(this, rest);
      for (const name in orig) capped[name] = orig[name];
      return capped;
    }

    return Object.getPrototypeOf(this).getCappedBoost.call(this, boosts);
  },

  clearVolatile(...args) {
    if (this.m && this.m.rocoBoosts) {
      for (const stat of Object.keys(this.m.rocoBoosts)) this.battle.add("debug", "gbrocostat", this.getSlot(), stat, 0);
      this.m.rocoBoosts = {};
    }
    return Object.getPrototypeOf(this).clearVolatile.apply(this, args);
  },

  getActionSpeed() {
    if (this.battle.__gbRocoEnabled && this.effectiveWeather()==="rocodream") return Math.max(1,8191-this.getStat("spe"));
    return Object.getPrototypeOf(this).getActionSpeed.call(this);
  },

  getStat(statName, unboosted, unmodified) {
    const en = this.battle && this.battle.dex && this.battle.dex.conditions.get("rocoenergy");
    if (!en || typeof en.rocoOn !== "function" || en.rocoOn(this.battle)) {
      const base = Object.getPrototypeOf(this).getStat.call(this, statName, true, unmodified);
      if (unboosted) return base;
      const stage = (this.boosts[String(statName).toLowerCase()] || 0)+(statName==="spe" ? 0 : this.m.permanentStats?.[statName] || 0);
      const value = Math.floor((base * Math.max(1, Math.min(109, 10 + stage))) / 10 * Math.max(0.1, 1 + ((this.m.rocoBoosts || {})[statName] || 0) / 10));
      if (statName !== "spe") return value;
      return Math.max(1, value + 10*(this.m.permanentStats?.spe || 0) + (this.m.rocoPermanentSpe || 0) + (this.volatiles?.rocooptics?.speed || 0));
    }
    const base = Object.getPrototypeOf(this).getStat.call(this, statName, unboosted, unmodified);
    if (unboosted) return base;
    const stage = this.m.rocoBoosts && this.m.rocoBoosts[String(statName).toLowerCase()] || 0;
    const extra = Math.floor(base * Math.max(1, Math.min(109, 10 + stage)) / 10);
    return statName === "spe" ? extra + (this.m.rocoPermanentSpe || 0) : extra;
  },

  calculateStat(statName, boost, modifier, statUser) {
    const en = this.battle && this.battle.dex && this.battle.dex.conditions.get("rocoenergy");
    if (!en || typeof en.rocoOn !== "function" || en.rocoOn(this.battle)) {
      const base = Object.getPrototypeOf(this).calculateStat.call(this, statName, 0, 1, statUser);
      return this.battle.modify(Math.floor((base * Math.max(1, Math.min(109, 10 + (boost || 0) + (this.m.permanentStats?.[statName] || 0)))) / 10 * Math.max(0.1, 1 + ((this.m.rocoBoosts || {})[statName] || 0) / 10)),
        modifier || 1);
    }
    const base = Object.getPrototypeOf(this).calculateStat.call(this, statName, boost, modifier, statUser);
    const stage = this.m.rocoBoosts && this.m.rocoBoosts[String(statName).toLowerCase()] || 0;
    const extra = Math.floor(base * Math.max(1, Math.min(109, 10 + stage)) / 10);
    return statName === "spe" ? extra + (this.m.rocoPermanentSpe || 0) : extra;
  },
}
