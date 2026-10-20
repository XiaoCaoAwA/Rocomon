{
  name: "Immortal",
  num: -20260922,
  rating: 4,
  desc: "When this Pokemon faints, it is revived at the end of the fourth following turn with half of its maximum HP, once per battle. Its status is cured by the revival.",
  shortDesc: "Revives 4 turns after fainting, at half max HP. Once per battle.",
  rocoBattleSide: "both",  /* 挂的是 immortalwait 那枚账本，不带 markPolarity ⇒ 不在那 23 枚印记里 */

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  /* 关键难点正是用户指出的那条：宝可梦一死，引擎就不再跑它的特性，所以「等 4 回合」这件事 */
  /* 不能记在特性或宝可梦身上，必须记在不会随它消失的地方 —— 阵营印记（side condition）。 */
  /* 这里把待复活的个体和到期回合交给 immortalwait 这条阵营印记去数。 */
  onFaint(pokemon) {
    const state = pokemon.abilityState;
    if (state.immortalUsed) return;
    /* 2026-10-11 甲方 ④「不朽还是原效果」⇒ 0.4.200 那句"先只堵漏"的问闸**整条撤掉**。
       理由（不是省事）：这一枚既不推洛克的印记、也不改能量价，它写的 `immortalwait` 是它自己的
       规则账本 ⇒ 两种玩法同一句，那句「己方有精灵正在等待复活」的播报两种档位都该出。
       判据 = Node 台 ABR 组 ③④ 两条（方向在 2026-10-11 翻过一次）+ 沙盒 ABX 组那条反向
       「immortal.js 里不许再出现 rocoOn」——**别哪天又把这句加回来**。
       历史留一笔：当时担心的是"关着玩法时洛克的复活流程在宝可对局里跑"，甲方复查之后判这条
       不是泄漏（倒下那只在本场确实不能再上场，那本账只是让它四回合后回来）。 */
    state.immortalUsed = true;
    const side = pokemon.side;
    side.addSideCondition("immortalwait", pokemon, this.effect);
    const pending = side.sideConditions.immortalwait;
    if (!pending) return;
    if (!pending.pending) pending.pending = [];
    pending.pending.push({ mon: pokemon, dueTurn: this.turn + 4 });
    /* 这里原来发过一条 hint：Cobblemon 认不得 hint 这个动词，会把整条原始日志（带 UUID、英文）
       直接红字印在战斗信息流里。玩家该看的那句由 immortalwait 的 -sidestart 播报负责。 */
  },

  /* 换下场不影响：印记在阵营上，特性也只记「本场用过一次」。 */
  onSwitchIn(pokemon) {
    if (pokemon.abilityState.immortalUsed === undefined) pokemon.abilityState.immortalUsed = false;
  },
}
