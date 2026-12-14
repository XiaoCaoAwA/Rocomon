{
  name: "Fangqing",
  num: -2026121301,
  accuracy: true,
  ignoreImmunity: true,
  basePower: 0,
  category: "Status",
  pp: 15,
  priority: 0,
  flags: {snatch: 1},
  target: "self",
  type: "rocolight",
  rocoBattleSide: "both",
  rocoEnergy: 1,
  desc: "光系技能威力永久增加50%；应对防御成功时改为增加100%。每层10%，洛克模式最多99层，换人保留，本场战斗结束清除。",
  shortDesc: "光系威力永久+50%；应对防御：改为+100%。",
  responds(battle, pokemon) {
    const defenses = new Set(["protect", "detect", "endure", "kingsshield", "spikyshield", "banefulbunker", "obstruct", "silktrap", "burningbulwark", "wideguard", "quickguard", "craftyshield", "matblock", "maxguard"]);
    const actions = [...(battle.queue && battle.queue.list || [])];
    for (const side of battle.sides) if (side && side !== pokemon.side) actions.push(...(side.choice.actions || []));
    return actions.some(action => {
      if (!action || action.choice !== "move" || !action.pokemon || action.pokemon.side === pokemon.side || !action.pokemon.hp || !action.pokemon.isActive) return false;
      if (battle.__gbRocoEnabled === true && action.pokemon.volatiles?.rocoduckdefense?.stunTurn === battle.turn) return false;
      const move = battle.dex.moves.get(action.moveid || action.move && (action.move.id || action.move));
      return move && move.exists && (move.rocoDefend === true || defenses.has(move.id));
    });
  },
  onModifyPriority(priority, pokemon) {
    return this.effect.responds(this, pokemon) ? priority + 1000 : priority;
  },
  onHit(pokemon, source, move) {
    const responded = this.dex.moves.get("fangqing").responds(this, source);
    if (responded && this.__gbRocoEnabled === true) {
      this.dex.conditions.get("rococounter").recordResponse?.(this, source);
      this.add("-rocoresponse", "fangqing", "defend");
    }
    source.m.fangqingStacks = Math.min(this.__gbRocoEnabled === true ? 99 : 9999, (source.m.fangqingStacks || 0) + (responded ? 10 : 5));
    source.side.addSideCondition("fangqingbuff", source, move);
    this.add("-activate", source, "move: Fangqing");
    return true;
  }
}
