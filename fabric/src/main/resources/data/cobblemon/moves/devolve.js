{
  name: "Devolve",
  rating: 3,
  desc: "The user forces the target to devolve, giving it 1 stack of Menghua. Only Pokemon that can revert a stage are affected. On a wild Pokemon the de-evolution lasts only until the battle ends or the player flees.",
  shortDesc: "Gives the target 1 Menghua stack: reverts it one evolution stage. Wild targets revert at battle end.",

  accuracy: 100,
  basePower: 0,
  category: "Status",
  pp: 10,
  priority: 0,
  /* 洛克能量能耗：不写就会掉进通用公式（那条只看威力/命中）。百科 energy=2 照抄 */
  rocoEnergy: 2,
  rocoBattleSide: "both",  /* 归属通道：both=两套都能用 / roco=只在洛克玩法 / vanilla=只在 cobblemon 玩法 */
  flags: { protect: 1, reflectable: 1, mirror: 1 },
  target: "normal",
  type: "Normal",

  onTry(source, target) {
    /* 可退化的精灵才可以获得萌化 —— 没有预进化就直接失败，不占出手。 */
    const cond = this.dex.conditions.get("menghua");
    if (!cond.exists || !cond.huadiePrevo) return false;
    if (!cond.huadiePrevo(this, target)) return false;
  },

  onHit(target, source, move) {
    const cond = this.dex.conditions.get("menghua");
    return cond.huadieApply(this, target) ? undefined : false;
  },
}
