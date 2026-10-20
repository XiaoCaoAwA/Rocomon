{
  name: "Best Partner",
  num: -20260929,
  rating: 4,
  desc: [
    "最好的伙伴 (Roco Kingdom, skill_000101 / game_id 200191): after this Pokemon damages a target",
    "with a super-effective move, its slot gains Partner Mark (Atk/Def/Spe +20%) and it regains 2 energy.",
    "The mark does not stack; a re-trigger only refreshes it and pays the energy again.",
    "Cobblemon system: the same trigger raises this Pokemon's Attack, Defense and Speed by one stage",
    "each (native boost ladder, +1 stage = x1.5), and repeats for every super-effective hit.",
  ],
  shortDesc: "Roco system: after dealing super-effective damage, gain 2 energy and give this slot Partner Mark (Atk/Def/Spe +20%). Cobblemon system: the same trigger raises own Atk/Def/Spe by one stage each.",
  rocoBattleSide: "roco",  /* 挂 partnermark 那枚印记 + 读能量定价 ⇒ 关着玩法时那两本账都不在 */
  rocoNativeDesc: true,    /* 甲方 2026-10-11 ③「切换系统后介绍也会变」⇒ 关着时屏上换 native 那一句 */

  flags: {
    failroleplay: 1,
    noreceiver: 1,
    noentrain: 1,
    notrace: 1,
    failskillswap: 1,
  },

  /* 判定只问那一座桥（0.4.120 唯一出处；桥断=默认开着）。
     ⚠ **`this` 有两种**：`on*` 处理器里的 `this` 是事件代理 ⇒ 写 `this.effect.xxx(…)`；
     而这些辅助函数是被 `this.effect.partnered(...)` 调进来的，进到函数里面 `this` 就**是**数据对象
     本身 ⇒ 里面只能写 `this.rocoOn(…)`（写 `this.effect.` 是 TypeError，不是静默）。 */
  rocoOn(pokemon) {
    const battle = pokemon && pokemon.battle;
    if (!battle) return true;
    const gateNow = battle.dex.conditions.get("rocoenergy");
    return !gateNow || !gateNow.exists || typeof gateNow.rocoOn !== "function" || gateNow.rocoOn() !== false;
  },

  /* ⚠ 2026-10-13 甲方把 cobblemon 那一侧改成了「造成克制伤害后，获得**攻防速各加一层**」
     ⇒ 旧的三颗静默乘子（`onModifyAtk/Def/Spe` + `chainModify(1.2, 1)`）整条摘掉。
     为什么能做成段位而上一版不能：他要的数从「+20%」换成了「一层」——
     原生一档段位 = **×1.5**（现读 `sim/pokemon.js:348 boostTable = [1,1.5,2,2.5,3,3.5,4]`），
     20% 在那张表里根本没有对应格，而"一层"有。⇒ 走 `Battle#boost` ⇒ 段位行、
     「…的攻击提高了！」那句战斗文字与引擎补的 `|-ability|` 都跟着动（这套呈现 0.4.82 起就是口径）。
     只留这一座判定，不留第二本"克制过没有"的账 ⇒ 连"一场只给一次"那枚标志也一起摘了
     （他那句话里没有"一场一次"，读到第二次克制再给一层才是这句话的字面意思）。 */
  /* 缝 = AfterMoveSecondarySelf，是引擎里唯一挂在**攻击方**身上的「我这招打完了」事件
     （sim/battle-actions.js:683；onDamage / Hit 那些都在防守方身上）。
     走到这里说明这招真的结算成功了：被守住/miss 在 runMove 里就 return 了。
     参数顺序照 abilities.js 里 magician 的写法（source=出手方, target=被打方, move）。 */
  onAfterMoveSecondarySelf(source, target, move) {
    if (!source || !target || !move || move.category === "Status") return;
    const hit = target.getMoveHitData(move);
    /* typeMod > 0 才是克制：0 是等倍、负数是抵抗，都不给。 */
    if (!hit || !(hit.typeMod > 0)) return;

    /* 开着 = 洛克的两句（挂 partnermark 印记 + 回 2 能量）；
       关着 = 他自己那三项段位各 +1（target 与 source 都是出手那只 ⇒ 自增益，`Battle#boost`
       对板凳那只直接 `return false`，但能走到这一支说明它正在场上出招）。
       ⚠ 故意**不**递第 5 参 `isSecondary`：那句引擎自己补的「<这只>的最好伙伴！」是这一格的
       可见证据（捉迷藏那一格压掉那句是甲方另点的口径，不能当成通用规矩往这里抄）。 */
    if (!this.effect.rocoOn(source)) {
      this.boost({ atk: 1, def: 1, spe: 1 }, source, source, this.effect);
      return;
    }

    source.side.addSideCondition("partnermark", source);

    /* 事件处理器里的 this 就是 Battle 本身（不是 effect handler），所以 this.battle 是 undefined
       —— 这里从宝可梦身上取 battle，两边都对得上。 */
    const battle = source.battle || this.battle;
    const energy = battle.dex.conditions.get("rocoenergy");
    if (!energy.exists || !energy.addEnergy) return;
    /* addEnergy 内部走 setEnergy，已经夹到 [0, 上限]，这里不用再判溢出。 */
    energy.addEnergy(battle, source, 2);
  },
}
