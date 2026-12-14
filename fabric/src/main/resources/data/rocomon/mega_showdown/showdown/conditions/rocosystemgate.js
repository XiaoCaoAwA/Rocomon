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
      const logger = this.enabled(battle) && battle.dex.conditions.get("rocobattlelog");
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
        /* Only the total is public. The five counters go to their owner via -rocoslots. */
        /* Do not turn the ledger into a dispellable side condition. */
        const offering = side.sideConditions?.fengxianmark?.stacks;
        if (this.enabled(battle) && offering > 0 && !values.fengxianmark)
          entries.push("fengxianmark:" + Math.min(99, offering) + ":0");
        const signature = entries.join(",");
        if (logger?.exists) logger.side(battle, side, values);
        if (signatures[side.id] !== signature) {
          signatures[side.id] = signature;
          battle.add("-rocomarks", side.id, signature);
        }
        const optics = battle.dex.conditions.get("rocooptics");
        if (optics.chips || logger?.exists) {
          for (let i = 0; i < side.active.length; ++i) {
            const slot = side.id + String.fromCharCode(97 + i);
            let personal = this.enabled(battle) && optics.chips ? optics.chips(side.active[i]) : "";
            if (logger?.exists) logger.personal(battle, slot, side.active[i], personal);
            const mh = this.enabled(battle) && side.active[i]?.hp && side.active[i].m.rocoMenghua;
            if (mh) personal += (personal ? "," : "") + "menghua:" + Math.min(9999, mh) + ":2";
            /* Per-slot HUD metadata only. One plus quarter-percent units so the
               positive stack field also carries an explicit zero for immunity. */
            if (values.freezemark && this.enabled(battle) && side.active[i]?.hp) {
              const freeze = battle.dex.conditions.get("freezemark");
              const pct = freeze.freezeRatio(battle, side.active[i], values.freezemark.stacks);
              personal += (personal ? "," : "") + "freezeline:" + (1 + Math.round(4 * pct)) + ":2";
            }
            if ((signatures[slot] || "") === personal) continue;
            signatures[slot] = personal;
            battle.add("-rocomarks", slot, personal);
          }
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
  /* Protect only the wild UUIDs attested by the server, in either mode.
     No prototype changes: simultaneous battles and owned pollution never share state. */
  installPollution(battle) {
    const wild = battle.__gbModeEffects?.pollutedWild;
    if (!wild) return;
    for (const p of battle.getAllPokemon()) {
      if (wild[p.uuid] !== true || p.m.rocoPollution || p.fainted || !p.hp) continue;
      const state = p.m.rocoPollution = {turn: null};
      const protectedNow = () => state.turn === battle.turn;
      const retire = () => {
        state.turn = battle.turn;
        p.hp = 1;
        p.switchFlag = false;
        p.forceSwitchFlag = false;
      };
      const damage = p.damage, faint = p.faint, heal = p.heal, sethp = p.sethp;
      p.damage = function(d, ...rest) {
        if (protectedNow()) return 0;
        if (state.turn === null && this.hp > 0 && d > 0 && battle.trunc(Math.max(1, d)) >= this.hp) {
          const lost = this.hp - 1;
          retire();
          /* spreadDamage/directDamage write the real split HP update immediately
             after this call. Place our transition right after that update. */
          state.pending = true;
          return lost;
        }
        return damage.call(this, d, ...rest);
      };
      p.faint = function(...args) {
        if (protectedNow()) return 0;
        if (state.turn === null && !this.fainted && !this.faintQueued) {
          const lost = Math.max(0, this.hp - 1);
          retire();
          battle.add("-damage", this, this.getHealth, "[silent]");
          battle.add("-rocopollution", this.getSlot(), this.uuid);
          return lost;
        }
        return faint.apply(this, args);
      };
      p.heal = function(...args) { return protectedNow() ? false : heal.apply(this, args); };
      p.sethp = function(...args) { return protectedNow() ? 0 : sethp.apply(this, args); };
    }
  },

  install(battle) {
    /* Socket servers only receive the initial snapshot through the native format. */
    const initial = battle.format?.rocomon;
    if (initial && !battle.__gbModeEffects) {
      battle.__gbModeEffects = initial.effects || {};
      battle.__gbRocoEnabled = initial.enabled === true;
      battle.__gbRocoNight = initial.night === true;
      battle.__gbRocoGrass = initial.grass === true;
      battle.__gbRocoSides = {};
      for (let i = 0; i < battle.sides.length; i++) battle.__gbRocoSides["p"+(i+1)] = battle.__gbRocoEnabled;
    }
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
      /* A socket battle can first install the gate on the first move request,
         after runAction("start"). The embedded bridge runs before sides exist. */
      if (battle.started) this.installPollution(battle);
      const nextTurn = battle.nextTurn;
      battle.nextTurn = function(...args) {
        for(const p of this.getAllPokemon()){
          const saved=p.m.rocoWishSlot;
          if(saved){
            const index=p.moveSlots.findIndex(slot=>slot.id==="yuanlichongji");
            if(index>=0)p.moveSlots[index]=saved;
            delete p.m.rocoWishSlot;
            delete p.m.rocoWishType;
          }
          /* A random charge can only reserve the next turn. Also expire it */
          /* after an interruption that skipped the move callback entirely. */
          const charge = p.volatiles.twoturnmove;
          if (charge?.rocoSource && charge.rocoStarted < this.turn)
            manager.withBattle(this,()=>p.removeVolatile("twoturnmove"));
          delete p.m.rocoModes;
          if (p.m.rocoDraws) this.dex.conditions.get("rocoborrow").restore(p);
        }
        if (this.rocoExchanges) manager.withBattle(this, () => this.dex.conditions.get("rocoborrow").applyExchanges(this));
        return nextTurn.apply(this,args);
      };
      const commit = battle.commitDecisions;
      battle.commitDecisions = function(...args){
        if(manager.enabled(this)&&this.requestState==="move"&&this.allChoicesDone()){
          for(const side of this.sides){
            if(!side || side.rocoWishLast===this.turn)continue;
            const wish=side.choice.actions.find(a=>a.choice==="move"&&a.pokemon?.m.rocoWishSlot&&a.moveid==="yuanlichongji");
            if(wish){
              /* Only a committed Wish cancels the stored attack. Preview,
                 toggle-off and undo must leave the free release intact. */
              const p=wish.pokemon, borrowed=p.m.rocoLockedSlot;
              if(borrowed && p.volatiles.twoturnmove?.move===borrowed.id){
                manager.withBattle(this,()=>p.removeVolatile("twoturnmove"));
                delete p.m.rocoDrawLock;
              }
              side.rocoWishLast=this.turn;
              side.rocoWishCount=(side.rocoWishCount||0)+1;
              this.add("-rocowish",side.id,this.turn);
            }
          }
        }
        return commit.apply(this,args);
      };
      battle.rocoEcho=function(uuid,turn=this.turn,moveId="chaoshengbo",dark){
        return manager.withBattle(this,()=>{
          if(turn!==this.turn || !manager.enabled(this) || this.requestState!=="move")return false;
          const p=this.getAllPokemon().find(q=>q.uuid===uuid && q.isActive && q.hp);
          if(!p || !p.side.activeRequest?.active || p.side.choice.actions.length ||
             p.volatiles.rocoduckdefense?.stunTurn===turn || p.getLockedMove())return false;
          const en=this.dex.conditions.get("rocoenergy");
          if(!en.MODE_MOVES.includes(moveId))return false;
          const slots=p.moveSlots.filter(s=>s.id===moveId);
          if(!slots.length)return false;
          const modes=p.m.rocoModes || (p.m.rocoModes={});
          const next=dark===undefined ? !modes[moveId] : dark;
          if(typeof next!=="boolean" || !!modes[moveId]===next)return false;
          modes[moveId]=next;
          for(const slot of slots){
            if(slot.disabled && slot.disabledSource!==en.name)continue;
            slot.disabled=en.getMoveEnergyPayment(this,p,this.dex.moves.get(slot.id),slot)>en.getEnergy(this,p);
            slot.disabledSource=slot.disabled ? en.name : "";
          }
          const request=p.side.activeRequest;
          request.active[p.side.active.indexOf(p)]=p.getMoveRequestData();
          p.side.emitRequest(request);
          return true;
        });
      };
      battle.rocoWish=function(uuid,type,turn=this.turn){
        return manager.withBattle(this,()=>{
          if(turn!==this.turn||!manager.enabled(this)||this.requestState!=="move")return false;
          const p=this.getAllPokemon().find(q=>q.uuid===uuid&&q.isActive&&q.hp);
          if(!p||p.volatiles.rocoduckdefense?.stunTurn===this.turn||!p.moveSlots[0]||p.moveSlots[0].id==="jueneng"||p.side.choice.actions.length)return false;
          if(!p.side.activeRequest?.active)return false;
          if(p.m.rocoWishSlot){
            p.moveSlots[0]=p.m.rocoWishSlot;
            delete p.m.rocoWishSlot;
            delete p.m.rocoWishType;
            const req=p.side.activeRequest;
            req.active[p.side.active.indexOf(p)]=p.getMoveRequestData();
            this.dex.conditions.get("rocoenergy").emit?.(this,p,true);
            p.side.emitRequest(req);
            return true;
          }
          if(p.side.rocoWishCount>=2||turn-p.side.rocoWishLast<3||p.side.active.some(q=>q?.m.rocoWishSlot))return false;
          /* Dragon Blood and Dragon Watch allow two specific alternatives.
             They do not turn an equipped charge into a borrowed one. */
          const pending = p.volatiles.twoturnmove;
          if (pending) {
            const locked = p.m.rocoLockedSlot;
            const draw = p.m.rocoDraws?.[pending.rocoSource];
            if (!locked || pending.move !== locked.id || draw?.slot !== locked ||
                !["jieyong","qunian","fuxie"].includes(draw.original.id)) return false;
          } else if (p.getLockedMove()) return false;
          type=String(this.__gbModeEffects?.bloodTypes?.[uuid] ?? type ?? "").toLowerCase();
          if(!/^roco(normal|grass|fire|water|light|ground|ice|dragon|electric|poison|bug|fight|fly|cute|ghost|dark|machine|magic)$/.test(type))return false;
          const m=this.dex.moves.get("yuanlichongji");
          if(!m.exists)return false;
          const en=this.dex.conditions.get("rocoenergy");
          p.m.rocoWishSlot=p.moveSlots[0];
          p.m.rocoWishType=type;
          p.moveSlots[0]={id:m.id,move:m.name,pp:1,maxpp:1,target:"normal",disabled:en.exists&&en.getEnergy(this,p)<en.getMoveEnergyPayment(this,p,m),disabledSource:"",used:false};
          const request=p.side.activeRequest;
          const i=p.side.active.indexOf(p);
          request.active[i]=p.getMoveRequestData();
          
          en.emit?.(this,p,true);
          p.side.emitRequest(request);
          return true;
        });
      };
      const originalAdd = battle.add;
      const logger = battle.dex.conditions.get("rocobattlelog");
      battle.add = function(...args) {
        if (logger.exists && manager.enabled(this)) logger.observe(this, args);
        const result = originalAdd.apply(this, args);
        if (args[0] === "-damage" && typeof args[2] === "function" && args[1]?.m?.rocoPollution?.pending) {
          const target = args[1];
          delete target.m.rocoPollution.pending;
          originalAdd.call(this, "-rocopollution", target.getSlot(), target.uuid);
        }
        /* The engine emits one unsplit HP event for attacks, recoil, direct
           costs and mark damage. Check after its split HP lines, never per viewer. */
        if ((args[0] === "-damage" || args[0] === "-sethp") && typeof args[2] === "function" &&
            manager.enabled(this) && args[1]?.side?.sideConditions?.freezemark) {
          this.dex.conditions.get("freezemark").checkThreshold(this, args[1]);
        }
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
            if (name === "runAction" && args[0]?.choice === "start") manager.installPollution(this);
            if (name === "runAction" && args[0]?.choice === "start" && !manager.enabled(this)) {
              const hidden = this.__gbModeEffects?.bloodlineHidden || {};
              for (const p of this.getAllPokemon()) {
                const id = hidden[p.uuid];
                if (!id) continue;
                p.moveSlots = p.moveSlots.filter(s => s.id !== id);
                p.baseMoveSlots = p.baseMoveSlots.filter(s => s.id !== id);
              }
            }
            /* Only a player-selected switch can activate Swift. */
            if (name === "runAction" && args[0]?.choice === "switch" && manager.enabled(this)) {
              const a = args[0];
              if (a.pokemon?.hp && a.target?.moveSlots?.some(slot => this.dex.conditions.get("rocoacademy").swift(this,this.dex.moves.get(slot.id))) && !a.sourceEffect && this.turn > 0) {
                a.target.m.rocoSwiftSwitch = this.turn;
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
        if (!next) delete battle.rocoExchanges;
        for (const p of battle.getAllPokemon()) {
          if (next) { energy.ensureJueneng(battle, p); energy.refillPP(p); }
          else {
            delete p.m.rocoModes;
            if (p.m.rocoDraws) battle.dex.conditions.get("rocoborrow").restore(p);
            delete p.m.rocoDrawLock;
            delete p.m.rocoTricks;
            delete p.m.rocoTrickNotices;
            if (p.m.rocoExchangeBase) {
              p.baseMoveSlots = p.m.rocoExchangeBase;
              p.moveSlots = p.baseMoveSlots.slice();
              delete p.m.rocoExchangeBase;
              delete p.m.rocoWishSlot;
              delete p.m.rocoWishType;
            }
            p.moveSlots = p.moveSlots.filter(s => s && s.id !== "jueneng");
            p.baseMoveSlots = p.baseMoveSlots.filter(s => s && s.id !== "jueneng");
            for (const slot of p.baseMoveSlots) delete slot.rocoGlass;
          }
        }
        if (battle.requestState === "move" && battle.sides.every(s => !s.choice.actions.length)) battle.makeRequest("move");
      });
    }
  },
}
