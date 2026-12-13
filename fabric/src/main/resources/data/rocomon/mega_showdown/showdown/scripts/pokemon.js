{

  getMoveRequestData() {
    const battle = this.battle;
    const gate = battle.dex.conditions.get("rocosystemgate");
    if (gate.exists) gate.install(battle);
    const cond = battle.dex.conditions.get("rocoenergy");
    if (cond.exists && cond.installBothSides) {
      cond.installBothSides(battle, this);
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

    const rv = battle.dex.conditions.get("rocodrive");
    if (rv.exists && rv.installBothSides) rv.installBothSides(battle, this);

    const nv = battle.dex.conditions.get("roconative");
    if (cond.exists && cond.rocoOn(battle) && nv.exists && nv.applyDisk) nv.applyDisk(battle, this);

    if (gate.exists) gate.emitMarks(battle);
    if (cond.exists && cond.emit) cond.emit(battle, this, true);
    if (cond.exists && cond.rocoOn(battle)) cond.refillPP(this);
    else {
      this.moveSlots = this.moveSlots.filter(s => s && s.id !== "jueneng");
      this.baseMoveSlots = this.baseMoveSlots.filter(s => s && s.id !== "jueneng");
    }
    return Object.getPrototypeOf(this).getMoveRequestData.call(this);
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

  getStat(statName, unboosted, unmodified) {
    const en = this.battle && this.battle.dex && this.battle.dex.conditions.get("rocoenergy");
    if (!en || typeof en.rocoOn !== "function" || en.rocoOn(this.battle)) {
      const base = Object.getPrototypeOf(this).getStat.call(this, statName, true, unmodified);
      if (unboosted) return base;
      const stage = this.boosts[String(statName).toLowerCase()] || 0;
      return Math.floor((base * Math.max(1, Math.min(109, 10 + stage))) / 10 * Math.max(0.1, 1 + ((this.m.rocoBoosts || {})[statName] || 0) / 10)) + (statName === "spe" ? (this.m.rocoPermanentSpe || 0) : 0);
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
      return this.battle.modify(Math.floor((base * Math.max(1, Math.min(109, 10 + (boost || 0)))) / 10 * Math.max(0.1, 1 + ((this.m.rocoBoosts || {})[statName] || 0) / 10)),
        modifier || 1);
    }
    const base = Object.getPrototypeOf(this).calculateStat.call(this, statName, boost, modifier, statUser);
    const stage = this.m.rocoBoosts && this.m.rocoBoosts[String(statName).toLowerCase()] || 0;
    const extra = Math.floor(base * Math.max(1, Math.min(109, 10 + stage)) / 10);
    return statName === "spe" ? extra + (this.m.rocoPermanentSpe || 0) : extra;
  },
}
