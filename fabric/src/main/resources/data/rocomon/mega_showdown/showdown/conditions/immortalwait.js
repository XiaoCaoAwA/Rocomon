{
  name: "Immortal Wait",
  /* 不朽的账本：记住谁等着复活、第几回合到期。挂阵营而不是挂宝可梦，因为阵亡的宝可梦 */
  /* 已经不在场上了，任何记在它身上的东西都不会再被引擎更新。 */
  /* 不带 markPolarity：它是账本不是印记，若被算进 1正1负互斥，上一枚印记就会把复活记录挤掉。 */
  effectType: "SideCondition",

  onSideStart(side) {
    this.add("-sidestart", side, this.effect.name);
  },

  onSideResidualOrder: 100,
  onSideResidual(side) {
    const pending = this.effectState.pending;
    if (!pending || !pending.length) {
      side.removeSideCondition(this.effect.id);
      return;
    }
    for (const entry of pending.slice()) {
      if (this.turn < entry.dueTurn) continue;
      pending.splice(pending.indexOf(entry), 1);
      /* 处理器里的 this 是 Battle，自定义函数挂在 effect 上，所以要 call 回去。 */
      this.effect.reviveForImmortal.call(this, entry.mon);
    }
    if (!pending.length) side.removeSideCondition(this.effect.id);
  },

  /* 复活配方照抄引擎自己的复苏祝福（sim/battle.js 的 case "revivalblessing"）： */
  /* 清 fainted、先置 1 血再 sethp 拉满、发 -heal。Pokemon#sethp 开头是 `if (!this.hp) return 0`， */
  /* 濒死个体 hp 已经是 0，所以不先给 1 血的话 sethp 直接不生效。Cobblemon 的 Java 解释器不认识 */
  /* -revive，但认识 -heal，所以必须走这条日志而不是新造一种行。 */
  reviveForImmortal(mon) {
    const side = mon.side;
    if (!mon.fainted) return;
    side.pokemonLeft++;
    if (mon.position < side.active.length) {
      this.queue.addChoice({ choice: "instaswitch", pokemon: mon, target: mon });
    }
    mon.fainted = false;
    mon.faintQueued = false;
    mon.subFainted = false;
    mon.status = "";
    mon.hp = 1;
    mon.sethp(mon.maxhp);
    this.add("-heal", mon, mon.getHealth, "[from] ability: Immortal");
  },

  onSideEnd(side) {
    this.add("-sideend", side, this.effect.name);
  },
}
