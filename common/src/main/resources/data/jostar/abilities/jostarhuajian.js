{
    name: "Jostar Huajian",
    rating: 4.5,
    flags: {breakable: 1},
    onDamagePriority: -30,
    onDamage(damage, target, source, effect) {
        if (!effect || effect.effectType !== "Move" || target.hp <= 0 || damage < target.hp) return;
        const stages = ["jostarhuadie", "jostarhuadiehuajianpapa", "jostarhuadiehuajianmaomao"];
        const index = stages.indexOf(target.species.id);
        if (index < 0 || index >= 2 || stages.indexOf(target.baseSpecies.id) < 0) return;
        const state = target.m.jostarHuajianFixed || {used: index, needsSync: false};
        if (state.used >= 2) return;
        const next = this.dex.species.get(stages[index + 1]);
        if (!next.exists || next.baseSpecies !== target.species.baseSpecies) return;
        if (!target.setSpecies(next, this.effect)) return;
        /* Retain the battle stage across switches, while preserving copied ability restoration. */
        target.baseSpecies = next;
        const comma = target.details.indexOf(",");
        target.details = next.name + (comma < 0 ? "" : target.details.slice(comma));
        if (target.terastallized) target.apparentType = target.terastallized;
        state.used++;
        state.stage = next.id;
        state.needsSync = false;
        target.m.jostarHuajianFixed = state;
        /* This condition only resynchronizes appearances after a same-battle revival. */
        target.side.addSideCondition("jostarhuajian", target, this.effect);
        this.add("-formechange", target, next.name, "[from] ability: Jostar Huajian");
        return 0;
    },
    condition: {
        onFaint(pokemon) {
            const state = pokemon.m.jostarHuajianFixed;
            if (state) state.needsSync = true;
        },
        onSwitchIn(pokemon) {
            const state = pokemon.m.jostarHuajianFixed;
            if (!state || !state.needsSync || pokemon.species.id !== state.stage) return;
            /* MSD restores the MC form on faint. Restore our battle appearance on re-entry,
               even if the ability has been suppressed or replaced; do not spend a charge. */
            state.needsSync = false;
            this.add("-formechange", pokemon, pokemon.species.name);
        }
    }
}
