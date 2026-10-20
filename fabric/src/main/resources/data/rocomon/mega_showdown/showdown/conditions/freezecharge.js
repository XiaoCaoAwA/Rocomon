{
  name: "Freeze Charge",
  /* 捉迷藏（skill_000039）挂在**挨冻结那一方**阵营上的罚单账本，一"次成功触发"记一层。
     ⚠ 纯数据条件，**不是印记**：没有 markPolarity / markKind ⇒
       · 不进 MarkCatalog 名册、不上名片那三行 chip、不发 -sidestart（与 rocofx / rocomarkgrant /
         roconative / rocodrive 同一族形状，沙盒 RD 组与 Node 台 U 组那份点名清单都要认它）；
       · 也**不会**被词条那一族「驱散印记」按 markKind 摘掉 —— 甲方 2026-10-10 定的就是
         「冻结解除与敌方换宠都不清掉罚单」，所以它连"可驱散"这一格都不该沾。
     持续多久：**挂到本场战斗结束**。不需要写清理代码 —— 阵营状态存在 Side 对象上，
     而 Side 是每场战斗新建的（`sim/battle.js:2797` 的 `new Side(...)` + `sim/side.js:87` 的
     `this.sideConditions = {}`，_probe/gw_zhuomichang_probe.js M6e 量到第二场是空表）。
     换人不清：这张表按**阵营**存，换人只换 side.pokemon 的下标（同一件事的另一面就是
     0.4.84 那次「印记跟着上一只」的病，那三枚跟槽的靠 markSlotBound 排除；这一枚本来就该跟阵营）。 */

  /* 加价那一半**不新写通道**：rocoenergy.applyCostMods 在算完基价之后，除了问出手方自己的特性，
     还逐格问它**阵营上每一个 side condition** 的 rocoModifyMoveCost（湿润印记那条 -1、奉献那档 -2
     走的就是这一句）。这里只回加数，夹回 1..8 由调用方做 ⇒ 「最终能耗必须重新经过现有能耗系统」
     这一条是结构上成立的，不是我记得去夹。
     ⚠ 状态从 pokemon.side 上现取，不从 this 上摸：这是数据对象上的函数，没有 effectState
     （铁律 #33/#36；奉献那份 fengxianmark.js 里写着同一条）。 */
  rocoModifyMoveCost(battle, pokemon, move, cost) {
    const s = pokemon && pokemon.side && pokemon.side.sideConditions &&
      pokemon.side.sideConditions.freezecharge;
    return cost + (s && s.plus ? s.plus : 0);
  },

  /* 第一次落地 = 第一次成功触发 ⇒ 记 1 层。
     ⚠ 不许在这里返回 false：那颗 addSideCondition 把 false 当"这一格不成立"，会把刚建的条目删掉。 */
  onSideStart() {
    this.effectState.plus = 1;
  },

  /* 槽上已经挂着 ⇒ 引擎只叫这颗（sim/side.js:222-226：有 onSideRestart 才调它，否则整次挂加都算失败）。
     所以"每次成功触发都 +1"这一格必须挂在**这颗**上，只挂 onSideStart 会一场只 +1。
     （_probe/gw_zhuomichang_probe.js M7b/M8b：同一枚标记挂两次 ⇒ start 恒 1、restart 1、价 +2。） */
  onSideRestart() {
    this.effectState.plus = (this.effectState.plus || 0) + 1;
    return true;
  },
}
