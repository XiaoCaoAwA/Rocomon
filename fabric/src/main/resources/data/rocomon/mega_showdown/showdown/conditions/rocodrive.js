{
  name: "Roco Drive",

  /* Contiguous drivers advance together. The displaced move goes back to the
     start of that run. Charge is not part of the skill ring. */
  step(row, n) {
    const size = row.length, next = new Array(size);
    for (let i = 0; i < size; ++i) {
      let dest = i;
      if (row[i].steps >= n) {
        dest = (i + 1) % size;
      } else {
        let prev = (i + size - 1) % size;
        while (row[prev].steps >= n) {
          dest = prev;
          prev = (prev + size - 1) % size;
        }
      }
      next[dest] = row[i];
    }
    return next;
  },

  /* Showdown's BeforeTurn runs AFTER selection. Instead, rotate while creating
     the move request, after native move correction and Wish restoration. */
  prepare(battle, pokemon) {
    if (!battle.__gbRocoEnabled || battle.requestState !== "move" || battle.turn < 1 ||
        !pokemon?.isActive || !pokemon.hp || pokemon.m.rocoDriveTurn === battle.turn ||
        pokemon.m.rocoWishSlot || pokemon.m.rocoDraws) return;
    const slots = pokemon.moveSlots, base = pokemon.baseMoveSlots;
    const machine = battle.dex.conditions.get("rocomachinery");
    const shuffle = pokemon.ability === "mangning" && !pokemon.ignoringAbility();
    const gear = pokemon.moveSlots.some(s => s?.id === "chilunniuju");
    if (gear) machine.gear(pokemon);
    const indices = [];
    let row = [], max = 0;
    for (let i = 0; i < slots.length; ++i) {
      const slot = slots[i];
      if (!slot || slot.id === "jueneng") continue;
      const move = battle.dex.moves.get(slot.id);
      if (move.rocoFixedSlot) continue;
      const own = slot.rocoSlotState || pokemon.m;
      const steps = (move.rocoDrive || 0) + (slot.id === "lunban" ? own.rocoShiftDrive || 0 : 0);
      if (slot.id === "lunban") delete own.rocoShiftDrive;
      const distance = Number.isSafeInteger(steps) && steps > 0 ? steps : 0;
      indices.push(i);
      row.push({slot, base:base?.[i], steps:distance});
      max = Math.max(max, distance);
    }
    delete pokemon.m.rocoShiftDrive;
    if (!max && !shuffle && !gear) return;
    pokemon.m.rocoDriveTurn = battle.turn;
    /* The opening menu keeps its saved order. Later rounds advance only the
       active Pokemon, including a replacement sent in last turn. */
    if (row.length < 2) return;
    if (battle.turn > 1) {
      for (let step = 1; step <= max; ++step) row = this.step(row, step);
      if (gear) machine.gear(pokemon, row, indices);
    }
    if (shuffle) {
      for (let i = row.length - 1; i > 0; --i) {
        const j = battle.random(i + 1);
        [row[i], row[j]] = [row[j], row[i]];
      }
    }
    const syncBase = base && !pokemon.transformed && indices.every(i => base[i]?.id === slots[i].id);
    for (let i = 0; i < row.length; ++i) {
      slots[indices[i]] = row[i].slot;
      if (syncBase) base[indices[i]] = row[i].base;
    }
    if (gear) machine.gear(pokemon);
  },
}
