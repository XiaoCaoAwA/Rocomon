{
  name: "Roco Drive",

  effectType: "SideCondition",

  driveTotal(pokemon) {
    if (!pokemon || !pokemon.moveSlots) return 0;
    const dex = pokemon.battle.dex;
    let t = 0;
    for (const s of pokemon.moveSlots) {
      if (!s || s.id === "jueneng") continue;
      const mv = dex.moves.get(s.id);
      if (mv && typeof mv.rocoDrive === "number") t += mv.rocoDrive;
    }
    return t;
  },

  rotate(pokemon, shift) {
    const slots = pokemon.moveSlots;
    if (!slots) return;
    const idxs = [];
    for (let i = 0; i < slots.length; i++) {
      if (slots[i] && slots[i].id !== "jueneng") idxs.push(i);
    }
    const m = idxs.length;
    if (m < 2) return;
    const s = ((shift % m) + m) % m;
    if (s === 0) return;
    const base = pokemon.baseMoveSlots;
    const old = idxs.map((i) => slots[i]);
    const oldBase = base ? idxs.map((i) => base[i]) : null;
    for (let j = 0; j < m; j++) {
      const src = (j - s + m) % m;
      slots[idxs[j]] = old[src];
      if (base) base[idxs[j]] = oldBase[src];
    }
  },

  installBothSides(battle, source) {
    for (const side of battle.sides) {
      if (!side || side.sideConditions.rocodrive) continue;
      side.addSideCondition("rocodrive", source);
    }
  },

  onBeforeTurn(pokemon) {
    if (!pokemon || !pokemon.moveSlots) return;
    const shift = this.effect.driveTotal(pokemon);
    if (shift > 0) this.effect.rotate(pokemon, shift);
  },
}
