{
  name: "RocoMarkGrant",
  /* #4 状态双轨的**声明表**（真源 = `packbuild/roco_status_marks.json`，生成器
     `packbuild/gen_roco_status_marks.py` —— 手改这一份会被下一次生成冲掉，铁律 #2）。

     这一份**不是印记、也不是会挂上槽的底座**：没有 `markPolarity` ⇒ `RocoScripts` 那条
     「按 markPolarity: 现扫」的通道不认它，Java 的 `MarkCatalog.tracks` 里也就没有它，
     它自己既不上 chip 行、也不发一条 `-sidestart`（铁律 #22：一条增减行 = Cobblemon 停 2 秒）。
     它只回答一个问题：「这条原生异常在洛克场次里要落下哪一枚洛克印记」——
     由 `rocoenergy` 在否决原生异常的那一刻来问（`dex.conditions.get("rocomarkgrant")`），
     与 0.4.111「rocoFx 查不到就 dex.conditions.get(键)」、0.4.124「特性挂标记、萌化来问」
     同一族形状：纯数据 + 一个问法，不需要把自己挂上任何槽。

     ⚠ 为什么"补印记"必须写在**否决那一颗处理器里**，而不是再挂一颗底座去听同一个 `SetStatus`：
     `sim/battle.js:665-690` 实测 handler 返回 false ⇒ `relayVar = false` ⇒ 循环 break，
     两颗侧条件抢同一个事件只有**先跑的那颗**有机会（顺序由 `speedSort` 定）⇒
     "第二颗底座负责补"会静默收不到事件，屏上就正是方案文档要避免的那个空洞。

     ⚠ 层数与免疫**一个字都不在这里说**：走的是各枚印记自己的 `markStackTotal`
     （`rocoMarkStacks || markTakeoverStacks || 1`）与各枚的 `markImmuneType(s)`；
     这里递过去的 sourceEffect 不带 `rocoMarkStacks` ⇒ 与 0.4.178 之前那条改道**逐字同一个形状**。
     下面那两条 `现读账` 注释是生成期从印记数据读回来的凭据，运行时不读（铁律 #38）。

     ⚠ 灼伤(brn)**故意没有行**：甲方 2026-10-08 只点名 slp/par，而 0.4.178 那份旧名单本来也没收它
     ⇒ 洛克场次里原生灼伤照旧走原生那颗胶囊。要收它 = 在 JSON 里加一行重跑生成器，不是在这里加。
     ⚠ 表里**有行 = 拦原生 + 落洛克印记**（同一条声明的两步），**没行 = 原生照旧**；
     旧的 `rocoenergy.statusTakeover` 那份名单因此整条退役，不留第二处会漂的判定。 */
  rocoStatusMarks: {
    "frz": {
      mark: "freezemark",
      basis: "甲方 2026-09-30 那五条改道口径里的「冻结」，0.4.178 旧表本来就有这一行 ⇒ 搬家；免疫依据 = `freezemark.js` 的 `markImmuneType: \"rocoice\"`（词条 1004「冰系精灵免疫此效果」）。",
      /* 现读账（运行时不读）：层数 1（封顶 20）、免疫 rocoice —— 出处是 freezemark.js 自己那几栏 */
    },
    "par": {
      mark: "paralyzemark",
      basis: "甲方 2026-10-08 点名的第二条：「当前明确至少：slp → sleepmark、par → paralyzemark」；载体例是他那句「电磁波」。层数依据 = `paralyzemark.js` 自己那栏 `markMaxStacks: 1`（甲方 2026-09-30「持续一个回合，无法叠加」）。",
      /* 现读账（运行时不读）：层数 1（封顶 1）、免疫 rocoelectric/electric —— 出处是 paralyzemark.js 自己那几栏 */
    },
    "psn": {
      mark: "poisonmark",
      basis: "甲方 2026-09-30 那五条改道口径里的「中毒」（原话记在 rocoenergy.js 那段块注释：这五条做成印记行的一层、不占槽）；0.4.178 那份 statusTakeover 本来就有这一行 ⇒ 本轮是**搬家不收窄**（AGENTS §3 的 0.4.129 那一格钉的就是这五条）。",
      /* 现读账（运行时不读）：层数 1（封顶 99）、免疫 rocopoison —— 出处是 poisonmark.js 自己那几栏 */
    },
    "slp": {
      mark: "sleepmark",
      basis: "甲方 2026-10-08 点名的第一条；载体例是他那句「催眠粉」。层数依据 = `sleepmark.js` 自己那栏 `markMaxStacks: 1`（同上，睡眠/麻痹那一档不照百科、照甲方 2026-09-30 的口径）。",
      /* 现读账（运行时不读）：层数 1（封顶 1）、免疫 无依据 ⇒ 这一格空着（甲方：没有写的不准猜） —— 出处是 sleepmark.js 自己那几栏 */
    },
    "tox": {
      mark: "poisonmark",
      basis: "同上：剧毒（tox）与中毒（psn）都落到中毒印记，这条是 0.4.5x 起就在跑的既有口径（旧表里 `tox: \"poisonmark\"`），不是本轮新映射。",
      /* 现读账（运行时不读）：层数 1（封顶 99）、免疫 rocopoison —— 出处是 poisonmark.js 自己那几栏 */
    }
  },

  /* 唯一对外的一问：这条原生状态该给哪枚印记；查不到就交回 null（= 这一条原生异常不归洛克规则管）。 */
  markFor(statusId) {
    if (!statusId) return null;
    const row = this.rocoStatusMarks[String(statusId).toLowerCase()];
    return row ? row.mark : null;
  }
}
