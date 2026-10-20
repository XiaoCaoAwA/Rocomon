{
  name: "ZhuaDaoNiLe",
  /* 抓到你了（洛克王国世界 skill_000219，宿主 = 雪影冰灵 pet_000546 = 雪影娃娃的首领形态，
     0.4.202 起随「只留有模型的」下架 ⇒ **今天屏上没有活体载体**，与 不朽/悼亡/破空/“国王”的威严 同一格）。
     百科原文逐字（现读 _probe/nrc/harvest/modules/Module_Pets_data_Skills.lua.txt）：
       「自己入场时敌方获得2层冻结，使敌方获得冻结时，也会使其获得全技能能耗+1。」
     ⚠ 这一条**两半都在同一枚特性上**。别和 捉迷藏 skill_000039 混起来 —— 那一条只有后半句
       （现读条目表 + Node 台 ZMC 组末尾那条反向断言都钉着），前半句从来不是它的。
     ⚠ 「入场」那一颗缝是量出来的，不是照名字推的（取证台 _probe/gw_entry_seam_probe.js，17 条 exit 0）：
       · 一次入场 ⇒ onStart 与 onSwitchIn **各恰好 1 次**（runSwitch 自己先派发 SwitchIn、再
         singleEvent("Start")，sim/battle-actions.js:242-275）⇒ 两颗都挂 = 同一刻算两遍
         = 2 条机器行 + 层数翻倍（那条负对照 E3d 量到的是 4 层）；
       · 但两颗**不等价**：onStart 还会在**中途换特性**那一刻再跑一次（sim/pokemon.js:1527-1529），
         而词条说的是「入场」⇒ 只挂 onSwitchIn（E8：换走再换回，onStart +1 而 onSwitchIn +0）。
     ⚠ 三件事一概不在这里重写（铁律 #38 一个出处）：层数算法在 freezemark 自己的 markStackTotal
       （只递 rocoMarkStacks，不写 2 层×N 的循环 —— 一条 -sidestart 停 2 秒，铁律 #22）、
       冰系免疫在 markImmuneType（E5 量到"特性不问也不抄"照样不落）、
       「关=全部还原」在那座桥（E4 量到闸=关时 addSideCondition 自己交回 false ⇒ 这里不必再问一遍）。
     ⚠ 后半句走的是 0.4.198 那颗**问句**：冻结落地时 freezemark 反过来问来源那一只的特性
       （conditions/freezemark.js 的 askLanded），所以入场那一次与打招那一次走的是同一条通知路
       ⇒ 两半共用同一张罚单账，不开第二本能耗账。 */
  num: -20261012,
  rating: 3,
  desc: [
    "Zhua Dao Ni Le (Roco Kingdom, skill_000219): when this Pokemon enters the battle, the foe's",
    "side gains 2 stacks of Freeze Mark; and whenever this Pokemon makes the foe gain Freeze Mark,",
    "that side also gains +1 energy cost on every move until the battle ends. Immunity, stack math",
    "and the roco-play gate all live in the mark itself, so an ice-type foe (or a Cobblemon-mode",
    "battle, where no Roco mark lands at all) simply never sees any of it.",
  ],
  shortDesc: "自己入场时敌方获得2层冻结，使敌方获得冻结时，也会使其获得全技能能耗+1。",
  rocoBattleSide: "roco",  /* 入场给对面阵营挂 freezemark（在册印记的落地与层数）、冻上再挂 freezecharge 那张改价罚单；闸=关时洛克的冻结根本不落 ⇒ 原生对局里两半都不成立，所以它也没有第二句介绍 */

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  /* 前半句：入场 ⇒ 对面阵营 2 层冻结。一次调用就递一次，层数交给印记自己算。 */
  onSwitchIn(pokemon) {
    pokemon.side.foe.addSideCondition("freezemark", pokemon, { rocoMarkStacks: 2 });
  },

  /* 后半句：与 捉迷藏 同一形状的两行（0.4.198 那颗问句就是为这一族开的 —— 作者给自己家的特性
     加"落地时给对面记一笔账"不用回来改冻结印记）。挂不上就什么都不做：addSideCondition 在
     "槽上已有 + 自己没有 onSideRestart" 时才交回 false，freezecharge 有 onSideRestart ⇒ 正常路径恒 true。 */
  rocoMarkLanded(handler, foeSide, source, markId) {
    if (markId !== "freezemark" || !foeSide) return;
    foeSide.addSideCondition("freezecharge", source);
  },
}
