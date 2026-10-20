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
  /* 洛克侧没有免疫：这条系别用的是原生 Rock，原生×原生那一格换回官方表后 Rock→幽灵是免疫码，
     不钉这行就会整条判死（0 血 + onHit 和星陨层数消耗都不跑）。 */
  ignoreImmunity: true,
  /* 洛克能量能耗：不写就会掉进通用公式（那条只看威力/命中）。吃满 3 层星陨的输出招，按洛克 1-5 的上段 */
  rocoEnergy: 5,
  rocoBattleSide: "both",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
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
