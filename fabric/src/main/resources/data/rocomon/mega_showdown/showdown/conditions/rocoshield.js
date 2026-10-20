{
  name: "Roco Shield",
  /* 防御那一族「减伤 N%」的本体：挂在出手方自己身上，只活一回合
     （回合末由 rococounter 的 onSideResidual 统一摘掉，所以不需要 duration 机制）。

     承受方改自己受到伤害的接缝是 onSourceModifyDamage —— battle-actions.js:2307 那行是
        runEvent("ModifyDamage", 攻击方, 承受方, move, 伤害)
     而 runEvent 的 onSource* 处理器查的是**第二个参数**（source=承受方）身上的效果，
     所以"我受到的伤害"要写成 onSourceModifyDamage（引擎里 dig/bounce 那批
     「被地震打到伤害翻倍」就是同一条路）。名字反直觉，但是量出来的。

     比例由招式在 onHit 里塞进 volatile 状态（left = 1 - 减伤比例），
     这样 54 条防御招共用这一枚 volatile，不用一条招配一张图。 */
  onSourceModifyDamage(damage, source, target, move) {
    const left = this.effectState.left;
    if (typeof left !== "number") return;
    return this.chainModify(left);
  },
}
