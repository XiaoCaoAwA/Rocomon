{
  name: "Roco System Gate",
  effectType: "SideCondition",
  enabled(battle) {
    return typeof battle.__gbRocoEnabled === "boolean" ? battle.__gbRocoEnabled : false;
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
            if (!manager.enabled(this)) {
              return key === "onStart" || key === "onSideStart" || key === "onRestart" || key === "onSideRestart" ? false : undefined;
            }
            return manager.withBattle(this, () => handler.apply(this, args));
          };
        }
        copies.set(effect, copy);
        return copy;
      };
    }
  },
  install(battle) {
    const manager = this;
    globalThis.__gbRocoBattle = battle;
    this.guardData(battle);
    if (!battle.__gbSystemGateInstalled) {
      battle.__gbSystemGateInstalled = true;
      for (const name of ["runAction", "runEvent", "singleEvent"]) {
        const original = battle[name];
        battle[name] = function (...args) {
          return manager.withBattle(this, () => original.apply(this, args));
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
