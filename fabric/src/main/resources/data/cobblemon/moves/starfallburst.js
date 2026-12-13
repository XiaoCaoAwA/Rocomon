{
  name: "Starfall Burst",
  rating: 2.5,
  desc: "The user calls down a meteor. This move gains 20 power for each Star Mark stack on the user's side, and spends all of those stacks when it hits.",
  shortDesc: "+20 power per Star Mark stack, then consumes every stack.",

  accuracy: 100,
  basePower: 60,
  category: "Special",
  pp: 5,
  priority: 0,

  ignoreImmunity: true,

  rocoEnergy: 5,
  rocoBattleSide: "both",
  flags: { protect: 1, mirror: 1 },
  target: "normal",
  type: "Rock",

  basePowerCallback(pokemon, target, move) {
    const state = pokemon.side.sideConditions["starmark"];
    if (!state) return move.basePower;
    return move.basePower + 20 * (state.stacks || 1);
  },

  onHit(target, source, move) {
    source.side.removeSideCondition("starmark");
  },
}
