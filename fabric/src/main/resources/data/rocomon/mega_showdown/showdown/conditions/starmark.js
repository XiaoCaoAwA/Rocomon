{
  name: "Star Mark",
  /* 星陨印记（词条 1035）：「印记效果，使用非幻系技能攻击拥有此印记的精灵时，会触发星陨印记，
     消耗全部星陨层数，对其造成额外的幻系伤害。」
     挨打的是持有方，所以它是**负面**印记（旧版当成正面资源、让自己招式吃层数，方向和百科相反）。
     挂在槽位上：下场不消失、由换上场的精灵继承；同极性互斥，一个槽位最多 1 正 + 1 负（词条 3010）。 */
  markPolarity: "negative",
  markKind: "mark",         /* 词条 3010：这一类才守「最多 1 正 + 1 负」 */
  markMaxStacks: 99,

  /* 百科 1035 只给了结构和"消耗全部层数"，没给每层的数值。这里按同表里另外两枚负面印记的量级取
     每层 5% 最大 HP（1014 中毒印记 3%、1019 棘刺印记 6%），集中在这一条常量上：
     甲方给准数以后只改这里，JS 和 lang 都不用再动。 */
  starMarkPercent: 5,

  /* 一次给几层、给完是多少层：层数写在招式上（rocoMarkStacks），印记自己一次算完。
     为什么必须一次算完 —— Cobblemon 每收到一条 -sidestart 就让战斗停 2 秒
     （SideStartInstruction → dispatchWaiting(2.0f)），旧写法一层一行，霜降 4 层停 8 秒、
     引燃 10 层停 20 秒。总层数写在行尾交给 Java（ShowdownLogParser 读第 4 段赋值）。 */
  markStackTotal(sourceEffect, current) {
    const cap = this.markMaxStacks || 99;
    const want = (sourceEffect && sourceEffect.rocoMarkStacks) || this.markTakeoverStacks || 1;
    return Math.min(cap, (current || 0) + want);
  },

  onSideStart(side, source, sourceEffect) {
    /* 词条 1013/3010：互斥只管印记那一类。减益（灼烧/中毒/冻结/引电/萌化/麻痹/睡眠）
       既不被踢掉，也不占印记的极性槽。 */
    /* 闸=关 ⇒ 一枚洛克的印记/减益都不许落地（甲方 2026-10-05 那句「关=全部还原」里
       唯一没跟闸的那一格：改道与胶囊跟着闸了，落印没跟）。判定只问那一座桥
       （0.4.120 那座，唯一出处），桥断=默认开着，与那座桥自己那条 `!== false` 同一侧；
       这里不留第二份口径（铁律 #38）。返回 false ⇒ 引擎自己把这一格摘掉
       （sim/side.js:238 singleEvent("SideStart") 假 ⇒ delete + 不发播报）。 */
    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (gateNow && gateNow.exists && typeof gateNow.rocoOn === "function"
        && gateNow.rocoOn() === false) return false;
    if (this.effect.markKind === "mark") {
      for (const id in side.sideConditions) {
        const other = this.dex.conditions.getByID(id);
        if (other.id !== this.effect.id && other.markKind === "mark"
            && other.markPolarity === this.effect.markPolarity) side.removeSideCondition(other.id);
      }
    }
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, 0);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
  },

  onSideRestart(side, source, sourceEffect) {
    /* 闸=关 ⇒ 一枚洛克的印记/减益都不许落地（甲方 2026-10-05 那句「关=全部还原」里
       唯一没跟闸的那一格：改道与胶囊跟着闸了，落印没跟）。判定只问那一座桥
       （0.4.120 那座，唯一出处），桥断=默认开着，与那座桥自己那条 `!== false` 同一侧；
       这里不留第二份口径（铁律 #38）。返回 false ⇒ 引擎自己把这一格摘掉
       （sim/side.js:238 singleEvent("SideStart") 假 ⇒ delete + 不发播报）。 */
    const gateNow = side.battle.dex.conditions.get("rocoenergy");
    if (gateNow && gateNow.exists && typeof gateNow.rocoOn === "function"
        && gateNow.rocoOn() === false) return false;
    if (this.effectState.stacks >= this.effect.markMaxStacks) return false;
    this.effectState.stacks = this.effect.markStackTotal(sourceEffect, this.effectState.stacks);
    this.add("-sidestart", side, this.effect.name, this.effectState.stacks);
    return true;
  },

  /* 触发点用 Hit 而不是 onAfterDamage：这份引擎根本没有 AfterDamage 事件
     （伤害路径是 battle.damage() → runEvent("Damage", ..., onSource=true)，那个 Damage 是
     攻方一侧的钩子，防守槽位上的印记收不到）。Hit 只在"这次真的打上了"时派发，而防守方
     槽位上的 side condition 会以 onHit 被找到（sim/battle.js 的 findEventHandlers：
     side === target 时查 `on` + 事件名），miss / 被保护 / 被免疫都不消耗层数 —— 和百科一致。
     额外的幻系伤害作为独立一段结算，卡片血条看到的是两段合计。 */
  onHitPriority: -19,
  onHit(target, source, move) {
    const stacks = this.effectState.stacks || 0;
    if (!stacks || !target || !target.hp) return;
    /* 「非幻系技能」—— 招式系别是幻系时不触发，层数原样留着 */
    if (String((move && move.type) || "").toLowerCase() === "rocomagic") return;
    this.effectState.stacks = 0;
    /* 夹 1 的理由同 thornmark（低上限宠上 floor 成 0 ⇒ 只播报不掉血）。 */
    this.damage(Math.max(1, Math.floor((target.maxhp * this.effect.starMarkPercent * stacks) / 100)),
      target, source || null, this.effect);
    target.side.removeSideCondition(this.effect.id);
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
