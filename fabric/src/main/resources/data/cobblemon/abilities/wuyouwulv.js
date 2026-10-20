{
  name: "Wuyouwulv",
  /* 无忧无虑（洛克王国世界 skill_000094，宿主 = 菊花梨 pet_000193）：
     百科原文「可获得的萌化层数不受限制。」
     ⚠ 2026-10-05 甲方发来的那份外部脚本写的却是「受到攻击后速度+1」—— 和词条无关，没收。
       这条特性只做一件事：给萌化那侧留一个标记，萌化自己来问（见 conditions/menghua.js）。 */
  num: -20261005,
  rating: 3,
  desc: [
    "Carefree (Roco Kingdom, skill_000094): this Pokemon's 萌化 (Menghua) stacks are not limited",
    "by the usual 99-stack ceiling. The flag is read by the Menghua condition itself, so any",
    "author can put `menghuaUnbounded: 1` on their own ability and get the same behaviour.",
  ],
  shortDesc: "Menghua stacks gained by this Pokemon are uncapped.",
  rocoBattleSide: "roco",  /* 只放宽萌化层数的上限；萌化不落 ⇒ 这一条在原生对局里什么都不做 */

  /* 萌化来问的这一格（与「能量问特性」rocoModifyMoveCost 同一形状：特性不翻能量的账）。 */
  menghuaUnbounded: 1,

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },
}
