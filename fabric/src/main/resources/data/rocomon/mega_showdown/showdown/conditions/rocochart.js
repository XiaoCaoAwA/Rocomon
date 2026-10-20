{
  name: "Roco Chart",
  /* 克制底座（#155 洛克「双倍克制封顶 3×」）。甲方 2026-10-02 定：「还有属性克制先修」。

     为什么必须做在伤害算完之后：这份引擎的双系不是查一张双系表，而是**指数相加** ——
       sim/battle-actions.js:2271  let typeMod = target.runEffectiveness(move)
       sim/pokemon.js:1748-1752    逐系 totalTypeMod += dex.getEffectiveness(攻方系, 这一个防守系)
       sim/dex.js:239-246          damageTaken 码 1 → +1（×2）、码 2 → -1（×0.5）、其余 → 0
       sim/battle-actions.js:2272  clampIntRange(typeMod, -6, 6)
       sim/battle-actions.js:2284  for (i<typeMod) baseDamage *= 2
     ⇒ typeMod 只能是整数，倍率只能是 2 的整数次幂。官方本地镜像 Module_Pets_data_Types 的
     取值集合是 [0.25, 0.5, 2, 3] —— **3 不是 2 的幂，在数据侧一个字都写不出来**。
     全量对过：102 行双系 × 18 攻方 = 1836 格里 41 格是「官方 3× / 我们相乘 4×」，
     官方 4× 为 0 格，0.25× 那一侧相乘就是对的（判据 _probe/roco_dual_chart_check.py）。
     所以只能在已经乘完的那一步把 4× 缩回 3×。

     缝 = sim/battle-actions.js:2306  runEvent("ModifyDamage", 攻方, 守方, 招式, baseDamage)：
     sim/battle.js:740 把 target 换成攻方的 side 之后，:752 只对「不是攻方那一侧」的 side
     condition 查 onFoe + 事件名 ⇒ 防守方那一侧的这份底座恰好命中一次；攻方自己那一侧查的是
     onModifyDamage（这里**故意不实现**）⇒ 同一发不会被缩两次。
     处理器实参顺序从 sim/battle.js:571 `const args = [target, source, sourceEffect]` +
     :576 `args.unshift(relayVar)` 读回来 = (damage, 攻方, 守方, 招式)，不是照名字猜的。
     return undefined 也安全：:675 `if (returnVal !== void 0) relayVar = returnVal`。

     判据「防守方带洛克系」用 id 前缀 roco：37 个系里以 roco 开头的正好 18 个、原生系没有一个
     撞这个前缀（TC 组现量，撞了会红）。免疫那一格走 dex.js:222 的码 3，在伤害计算之前就被
     runImmunity 挡掉，根本到不了这条缝 ⇒ 原生内战归还的那 8 格免疫一格不动。
     原生×原生相乘出的 4×（实测 122 格）同样不许动 —— 那是 §2 的红线，两套表永不合并。 */
  effectType: "SideCondition",

  onFoeModifyDamage(damage, attacker, defender, move) {
    if (!defender || !move || !move.type) return;
    /* 指数和现读 :2273 刚写进 moveHitData 的那个数，**不调 getMoveHitData**：那个方法在
       "这份 move 还没有 moveHitData"时会往里补一个 `{}`，而 dex 缓存里那份 Move 是 deepFreeze
       过的 —— 补字段当场抛 "object is not extensible"（Node 台真抛过一次，真机上等价于
       一整回合的红色 fatal）。读不到就当这一发没走常规伤害计算，不封顶也不写。 */
    const hit = move.moveHitData && move.moveHitData[defender.getSlot()];
    if (!hit || !(hit.typeMod >= 2)) return;
    const types = defender.getTypes();
    let rocoDefender = false;
    for (const t of types) {
      if (String(t).toLowerCase().indexOf("roco") === 0) rocoDefender = true;
    }
    if (!rocoDefender) return;
    /* 相乘出来的 2^n 缩回官方封顶的 3×。n 只会是 2（每个防守系最多 +1，双系封顶 +2），
       写成 2 的幂是为了"万一以后有 n>2 也还是封顶 3×"，不是给现在多分支。 */
    return Math.floor((damage * 3) / Math.pow(2, hit.typeMod));
  },

  installBothSides(battle, source) {
    for (const side of battle.sides) {
      if (!side || side.sideConditions.rocochart) continue;
      side.addSideCondition("rocochart", source);
    }
  },

  /* 不发 -sidestart：这是系统底座，不是玩家看得见的印记（同 rocogain / rococritzero）。 */
}
