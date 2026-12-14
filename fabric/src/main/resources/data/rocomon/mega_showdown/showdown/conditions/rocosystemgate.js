{
  name: "Roco System Gate",
  effectType: "SideCondition",
  enabled(battle) {
    return typeof battle.__gbRocoEnabled === "boolean" ? battle.__gbRocoEnabled : false;
  },
  conditionAllowed(battle, id, effect) {
    if (this.enabled(battle)) return true;
    if (id === "rocogain") return true;
    return !!effect.markKind && !["burnmark", "freezemark", "paralyzemark", "sleepmark", "poisonmark", "toxicmark"].includes(id);
  },
  withBattle(battle, callback) {
    const old = globalThis.__gbRocoBattle;
    globalThis.__gbRocoBattle = battle;
    try { return callback(); } finally { globalThis.__gbRocoBattle = old; }
  },
  guardData(battle) {
    const manager = this;
    const passive = new Set(["rocosystemgate", "rocoenergy", "roconative", "rocomarkfollow"]);
    for (const [table, kind] of [[battle.dex.conditions, "condition"], [battle.dex.abilities, "ability"]]) {
      if (!table || table.__gbModeGuarded) continue;
      table.__gbModeGuarded = true;
      const original = table.getByID;
      const copies = new WeakMap();
      table.getByID = function (id) {
        const effect = original.call(this, id);
        if (!effect || !effect.exists) return effect;
        const custom = kind === "condition" ?
          !passive.has(id) && (effect.markKind || id.startsWith("roco") || /mark$/.test(id) && effect.markPolarity) :
          effect.rocoBattleSide === "roco" && !effect.rocoNativeDesc;
        if (!custom) return effect;
        if (copies.has(effect)) return copies.get(effect);
        const copy = Object.assign(Object.create(Object.getPrototypeOf(effect)), effect);
        for (const key of Object.keys(copy)) {
          if (!/^on[A-Z]/.test(key) || typeof copy[key] !== "function" || key === "onEnd" || key === "onSideEnd") continue;
          const handler = copy[key];
          copy[key] = function (...args) {
            if (!manager.enabled(this) && !(kind === "ability" && this.__gbModeEffects && (this.__gbModeEffects.fallbackAbilities || []).includes(id)) && !(kind === "condition" && manager.conditionAllowed(this, id, effect))) {
              return key === "onStart" || key === "onSideStart" || key === "onRestart" || key === "onSideRestart" ? false : undefined;
            }
            return manager.withBattle(this, () => {
              this.__gbRocoEffectDepth = (this.__gbRocoEffectDepth || 0) + 1;
              try { return handler.apply(this, args); }
              finally { this.__gbRocoEffectDepth--; }
            });
          };
        }
        copies.set(effect, copy);
        return copy;
      };
    }
  },
  emitMarks(battle) {
    if (!battle.sides || battle.__gbEmittingMarks) return;
    battle.__gbEmittingMarks = true;
    try {
      const signatures = battle.__gbMarkSignatures || (battle.__gbMarkSignatures = {});
      for (const side of battle.sides) {
        if (!side) continue;
        const entries = [];
        const values = Object.assign({}, (battle.__gbMarkBroadcasts || {})[side.id]);
        for (const id of Object.keys(side.sideConditions || {}).sort()) {
          const effect = battle.dex.conditions.get(id), state = side.sideConditions[id];
          if (!effect.markKind || !this.conditionAllowed(battle, id, effect)) continue;
          const personal = effect.markStacksField;
          const personalStacks = personal ? Math.max(0, ...side.active.map(p => p && p.hp && p.m ? Number(p.m[personal]) || 0 : 0)) : 0;
          if (personal && personalStacks <= 0) { delete values[id]; continue; }
          const stacks = Math.max(1, Math.min(9999, Math.trunc(personal ? personalStacks : state.stacks || 1)));
          const polarity = effect.markPolarity === "positive" ? 0 : effect.markPolarity === "negative" ? 1 : 2;
          values[id] = {stacks, polarity};
        }
        for (const id of Object.keys(values).sort()) {
          const effect = battle.dex.conditions.get(id), value = values[id];
          if (effect.markKind && this.conditionAllowed(battle, id, effect)) entries.push(id + ":" + value.stacks + ":" + value.polarity);
        }
        const signature = entries.join(",");
        if (signatures[side.id] !== signature) {
          signatures[side.id] = signature;
          battle.add("-rocomarks", side.id, signature);
        }
      }
    } finally { battle.__gbEmittingMarks = false; }
  },
  boost(battle, boosts, pokemon) {
    if (!pokemon || !pokemon.hp) return false;
    const table = pokemon.m.rocoBoosts || (pokemon.m.rocoBoosts = {});
    let changed = false;
    for (const stat of ["atk", "def", "spa", "spd", "spe"]) {
      if (!Number.isFinite(boosts[stat])) continue;
      const old = table[stat] || 0;
      table[stat] = Math.max(-99, Math.min(99, old + Math.trunc(boosts[stat])));
      if (old !== table[stat]) {
        changed = true;
        battle.add("debug", "gbrocostat", pokemon.getSlot(), stat, table[stat]);
      }
    }
    return changed;
  },
  install(battle) {
    const manager = this;
    globalThis.__gbRocoBattle = battle;
    this.guardData(battle);
    const speciesTable = battle.dex.species;
    if (speciesTable && !speciesTable.__gbModeTypes) {
      speciesTable.__gbModeTypes = true;
      const getSpecies = speciesTable.getByID;
      speciesTable.getByID = function(id) {
        const species = getSpecies.call(this, id);
        const active = globalThis.__gbRocoBattle;
        const types = active && active.__gbModeEffects && active.__gbModeEffects.speciesTypes;
        const row = types && types[id];
        if (!species || !species.exists || !row || !row.length) return species;
        const resolved = row.map(t => active.dex.types.get(t)).filter(t => t && t.exists).map(t => t.name);
        if (resolved.length !== row.length) return species;
        const copy=Object.assign(Object.create(Object.getPrototypeOf(species)), species, {types:resolved});
        const data=active.__gbModeEffects.namespaceData||{}, profile=(data.species_modes||{})[id]||(data.species||{})[id];
        if(profile){const stats=profile.baseStats||profile.stats;if(stats){const keys={attack:"atk",defence:"def",special_attack:"spa",special_defence:"spd",spatk:"spa",spdef:"spd",speed:"spe"};copy.baseStats=Object.assign({},species.baseStats);for(const key of Object.keys(stats))copy.baseStats[keys[key]||key]=stats[key];}}
        return copy;
      };
    }

    for (const kind of ["moves", "abilities"]) {
      const table = battle.dex[kind];
      if (table.__gbJsonConfigured) continue;
      table.__gbJsonConfigured = true;
      const original = table.getByID;
      table.getByID = function(id) {
        const effect = original.call(this, id);
        const active = globalThis.__gbRocoBattle;
        const config = active && active.__gbModeEffects;
        const scripts = config && config.namespaceData && config.namespaceData[kind];
        let baseEffect = effect;
        if (scripts && typeof scripts[id] === "string") {
          const parsed = Function("return (" + scripts[id] + "\n)")();
          baseEffect = Object.assign(Object.create(Object.getPrototypeOf(effect)), effect);
          for(const key of Object.keys(baseEffect))if(/^on[A-Z]/.test(key))delete baseEffect[key];
          Object.assign(baseEffect,parsed,{id,exists:true,effectType:kind === "moves" ? "Move" : "Ability"});
        }
        const row = config && config[kind] && config[kind][id];
        if (!row) return baseEffect;

        const created = kind === "abilities" && row.create === true;
        if ((!effect || !effect.exists) && !created) return effect;
        let copy;
        if (created && (!effect || !effect.exists)) {
          const prototype = Object.getPrototypeOf(original.call(this, "pressure"));
          copy = Object.assign(Object.create(prototype), {id, name:row.name || id, exists:true,effectType:"Ability",gen:9,num:0,rating:0,flags:{},isNonstandard:null});
        } else copy = Object.assign(Object.create(Object.getPrototypeOf(baseEffect)), baseEffect);
        if (kind === "abilities" && row.replaceEffects === true) for (const key of Object.keys(copy)) if (/^on[A-Z]/.test(key)) delete copy[key];
        if (typeof row.name === "string") copy.name = row.name;
        if (typeof row.description === "string") { copy.desc = row.description; copy.shortDesc = row.description; }
        if (kind === "moves") for (const key of ["basePower", "accuracy", "priority"]) if (Number.isInteger(row[key])) copy[key] = row[key];
        if (typeof row.powerMultiplier === "number") {
          const previous = copy.onBasePower;
          copy.onBasePower = function(power, source, target, move) {
            const result = previous && previous.call(this, power, source, target, move);
            return typeof result === "number" ? result * row.powerMultiplier : this.chainModify([Math.round(row.powerMultiplier * 4096), 4096]);
          };
        }
        for (const event of Object.keys(row.effects || {})) {
          const previous = copy[event];
          copy[event] = function(...args) {
            const result = previous && previous.apply(this, args);
            if (result === false || result === null) return result;
            let self, target, move;
            if (event === "onDamagingHit") {self=args[1]; target=args[2]; move=args[3];}
            else if (kind === "moves" && event === "onHit") {target=args[0]; self=args[1]; move=args[2];}
            else {self=args[0]; target=args[1]; move=args[2];}
            if (!self || !self.hp) return result;
            for (const action of row.effects[event]) {
              const recipient = action.target === "target" ? target : self;
              if (!recipient || !recipient.hp) continue;
              if (action.type === "rocoBoost") manager.boost(this, action.stats, recipient);
              else if (action.type === "heal") this.heal(Math.floor(recipient.maxhp * action.percent / 100),recipient,self,copy);
              else if (action.type === "drain" && move && move.totalDamage > 0) this.heal(Math.floor(move.totalDamage * action.percent / 100),recipient,self,copy);
            }
            return result;
          };
        }
        return copy;
      };
    }
    if (!battle.__gbSystemGateInstalled) {
      battle.__gbSystemGateInstalled = true;
      const originalAdd = battle.add;
      battle.add = function(...args) {
        const result = originalAdd.apply(this, args);
        if (args[0] === "-sidestart" || args[0] === "-sideend") {
          const side = typeof args[1] === "string" ? args[1].split(":")[0] : args[1] && args[1].id;
          const id = String(args[2] || "").toLowerCase().replace(/^condition:\s*/, "").replace(/[^a-z0-9]/g, "");
          const effect = this.dex.conditions.get(id);
          if (/^p[1-4]$/.test(side) && effect.markKind) {
            const all = this.__gbMarkBroadcasts || (this.__gbMarkBroadcasts = {});
            const marks = all[side] || (all[side] = {});
            if (args[0] === "-sideend") delete marks[id];
            else marks[id] = {stacks:Math.max(1,Math.min(9999,Math.trunc(Number(args[3]) || 1))),polarity:effect.markPolarity === "positive" ? 0 : effect.markPolarity === "negative" ? 1 : 2};
          }
        }
        return result;
      };
      const originalBoost = battle.boost;
      battle.boost = function(boosts, target, source, effect, ...rest) {
        const roco = this.__gbRocoEffectDepth > 0 || effect && (effect.markKind || effect.rocoBattleSide === "roco");
        if (!manager.enabled(this) && roco) return manager.boost(this, boosts, target || this.event && this.event.target);
        return originalBoost.call(this, boosts, target, source, effect, ...rest);
      };
      for (const name of ["runAction", "runEvent", "singleEvent"]) {
        const original = battle[name];
        battle[name] = function (...args) {
          return manager.withBattle(this, () => {
            if (name === "runAction" && args[0]?.choice === "start" && !manager.enabled(this)) {
              const hidden = this.__gbModeEffects?.bloodlineHidden || {};
              for (const p of this.getAllPokemon()) {
                const id = hidden[p.uuid];
                if (!id) continue;
                p.moveSlots = p.moveSlots.filter(s => s.id !== id);
                p.baseMoveSlots = p.baseMoveSlots.filter(s => s.id !== id);
              }
            }
            try { return original.apply(this, args); }
            finally { if (name === "runAction") manager.emitMarks(this); }
          });
        };
      }
    }
    const next = this.enabled(battle), last = battle.__gbLastGate;
    battle.__gbLastGate = next;
    if (last !== undefined && last !== next) {
      this.withBattle(battle, () => {
        const energy = battle.dex.conditions.get("rocoenergy");
        for (const p of battle.getAllPokemon()) {
          if (next) { energy.ensureJueneng(battle, p); energy.refillPP(p); }
          else {
            p.moveSlots = p.moveSlots.filter(s => s && s.id !== "jueneng");
            p.baseMoveSlots = p.baseMoveSlots.filter(s => s && s.id !== "jueneng");
          }
        }
        if (battle.requestState === "move" && battle.sides.every(s => !s.choice.actions.length)) battle.makeRequest("move");
      });
    }
  },
}
