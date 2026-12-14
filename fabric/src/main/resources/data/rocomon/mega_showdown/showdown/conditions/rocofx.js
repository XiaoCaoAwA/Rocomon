{
  name: "Roco Fx",

  effectType: "SideCondition",

  BUILTIN_VERBS: ["boost", "clear", "combo", "comboActor", "drain", "drainOnce", "energy",
                  "fengxian", "heal", "hpBelow", "mark", "menghua", "power", "retreat", "steal", "swap"],

  PRE_KEYS: ["power", "combo", "drainOnce"],

  preMove(battle, pokemon, move) {
    const spec = move && move.rocoFx;
    if (!spec || !pokemon) return;

    if (spec.hpBelow && !(pokemon.hp > 0 && pokemon.hp * 100 < pokemon.maxhp * spec.hpBelow)) return;
    if (spec.power) move.basePower = (move.basePower || 0) + spec.power;
    if (spec.powerPermanent) move.basePower = (move.basePower || 0) + (pokemon.m.rocoPermanentPower || 0);
    if (spec.combo && move.multihit) move.multihit += spec.combo;
    if (spec.drainOnce) {
      const g = battle.dex.conditions.get("rocogain");
      if (g.exists && g.addDrainOnce) g.addDrainOnce(battle, pokemon, spec.drainOnce);
    }
  },

  apply(battle, source, target, move, who) {
    const spec = move && move.rocoFx;
    if (!spec || !source) return;
    const foe = who === "self" ? source : (target || source);
    if (foe && !foe.m) foe.m = {};
    const side = (mon) => (mon && mon.side) || null;
    const cond = (id) => battle.dex.conditions.get(id);

    if (spec.heal) {
      const amount = Math.floor(foe.maxhp * spec.heal / 100);
      battle.heal(amount || 1, foe, source, move);
    }
    if (spec.energy) {
      const en = cond("rocoenergy");
      if (en.exists && en.addEnergy) en.addEnergy(battle, foe, spec.energy);
    }
    if (spec.steal) {

      const en = cond("rocoenergy");
      const from = who === "self" ? target : source;
      const to = who === "self" ? source : target;
      if (en.exists && en.addEnergy && en.getEnergy && from && from.isActive && from.hp && to) {
        const got = Math.min(spec.steal, en.getEnergy(battle, from));
        if (got > 0) en.addEnergy(battle, from, -got);
        if (got > 0) { en.addEnergy(battle, to, got); to.m.stoleEnergy = true; }
      }
    }
    if (spec.boost) {

      battle.boost(spec.boost, foe, source, move);
    }
    if (spec.speedPermanent && foe) {
      if (battle.__gbRocoEnabled) cond("rocooptics").addPermanent(foe.m, "spe", spec.speedPermanent, "rocoPermanentSpe");
      else foe.m.rocoPermanentSpe = (foe.m.rocoPermanentSpe || 0) + spec.speedPermanent;
    }
    if (spec.powerPermanent && foe) {
      if (battle.__gbRocoEnabled) cond("rocooptics").addPermanent(foe.m, "power", spec.powerPermanent, "rocoPermanentPower");
      else foe.m.rocoPermanentPower = (foe.m.rocoPermanentPower || 0) + spec.powerPermanent;
    }
    if (spec.mark) {

      const s = side(foe);
      if (spec.mark === "menghua" && battle.__gbRocoEnabled) cond("menghua").gain(battle, foe, move);
      else if (s && (!foe.hp || !target || target.hp)) s.addSideCondition(spec.mark, source, move);
    }
    if (spec.fengxian) {

      const s = side(source);
      const m = cond("fengxianmark");

      if (s && m.exists && !(move && move.hit > 1)) s.addSideCondition("fengxianmark", source, move);
    }
    if (spec.drain) {
      const g = cond("rocogain");
      if (g.exists && g.setDrain) g.setDrain(battle, foe, spec.drain);
    }
    if (spec.comboActor) {
      const g = cond("rocogain");
      if (g.exists && g.addCombo) g.addCombo(battle, foe, spec.comboActor);
    }
    if (spec.menghua) {
      const mh = cond("menghua");
      if (mh.exists && mh.gain) mh.gain(battle, foe, move);
    }
    if (spec.swap) this.swapSlots(foe, spec.swap);
    if (spec.retreat) {
      if ((spec.retreat === "self" || spec.retreat === "both") && source.hp && battle.canSwitch(source.side)) {
        source.switchFlag = move.id;
      }
      if (spec.retreat === "foe" || spec.retreat === "both") {
        if (target && target.hp && battle.canSwitch(target.side)) target.forceSwitchFlag = true;
      }
    }
    if (spec.clear) {
      this.clearConditions(battle, spec.clear, source, target, move);
      if (spec.clear === "boosts" || spec.clear === "all") {
        if (target && target.m) {
          target.m.rocoPermanentSpe = 0;
          target.m.rocoPermanentPower = 0;
        }
      }
    }

    this.runCustom(battle, "fxApply", [battle, source, target, move], spec, who);
  },

  runCustom(battle, hook, args, spec, who) {
    const builtin = this.BUILTIN_VERBS || [];
    const hits = [];
    for (const key of Object.keys(spec)) {
      if (builtin.indexOf(key) >= 0) continue;
      const d = battle.dex.conditions.get(key);
      if (!d || !d.exists || typeof d[hook] !== "function") continue;
      hits.push([typeof d.rocoFxOrder === "number" ? d.rocoFxOrder : 100, d, d[hook], key]);
    }

    hits.sort((a, b) => a[0] - b[0]);
    for (const h of hits) {

      h[2].apply(h[1], args.concat([spec[h[3]], who]));
    }
    return hits.length;
  },

  swapSlots(pokemon, how) {
    const slots = pokemon && pokemon.moveSlots;
    if (!slots) return;
    const base = pokemon.baseMoveSlots;
    for (const arr of [slots, base]) {
      if (!arr) continue;
      const idxs = [];
      for (let i = 0; i < arr.length; i++) {
        if (arr[i] && arr[i].id !== "jueneng") idxs.push(i);
      }
      if (idxs.length < 2) continue;
      if (how === "pair") {
        for (let j = 0; j + 1 < idxs.length; j += 2) {
          const a = idxs[j], b = idxs[j + 1];
          const t = arr[a];
          arr[a] = arr[b];
          arr[b] = t;
        }
      } else {

        const m = idxs.length;
        const s = 1 % m;
        const old = idxs.map((i) => arr[i]);
        for (let j = 0; j < m; j++) arr[idxs[j]] = old[(j - s + m) % m];
      }
    }
  },

  clearConditions(battle, spec, source, target, move) {
    const sides = spec.side === "self" ? [source.side]
      : spec.side === "both" ? [source.side, target && target.side]
        : (target && target.side ? [target.side] : []);
    let layers = 0;
    for (const s of sides) {
      if (!s) continue;
      if (battle.__gbRocoEnabled && s.active.length > 1 && (!spec.kind || ["any","debuff"].includes(spec.kind))) {
        const holder = s === source.side ? source : target;
        if (holder?.m.rocoMenghua) {
          const took = Math.min(holder.m.rocoMenghua, spec.layers ?? 99);
          holder.m.rocoMenghua -= took;
          layers += took;
        }
      }
      for (const id in s.sideConditions) {
        const st = s.sideConditions[id];
        const cond = battle.dex.conditions.getByID(id);
        if (!cond || !cond.exists || !cond.markKind || cond.markPermanent || cond.markKind === "ability") continue;
        if (spec.kind && spec.kind !== "any" && cond.markKind !== spec.kind) continue;
        const want = typeof spec.layers === "number" ? spec.layers : 99;
        const have = st.stacks || 1;
        const took = have < want ? have : want;
        const left = have - took;
        layers += took;
        if (left > 0) {
          st.stacks = left;

          battle.add("-sidestart", s, cond.name, left);
        } else {
          s.removeSideCondition(id);
        }
      }
    }
    return layers;
  },

}
