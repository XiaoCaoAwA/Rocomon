{
  name: "RocoMarkGrant",

  rocoStatusMarks: {
    "frz": {
      mark: "freezemark",
      basis: "甲方 2026-09-30 那五条改道口径里的「冻结」，0.4.178 旧表本来就有这一行 ⇒ 搬家；免疫依据 = `freezemark.js` 的 `markImmuneType: \"rocoice\"`（词条 1004「冰系精灵免疫此效果」）。",

    },
    "par": {
      mark: "paralyzemark",
      basis: "甲方 2026-10-08 点名的第二条：「当前明确至少：slp → sleepmark、par → paralyzemark」；载体例是他那句「电磁波」。层数依据 = `paralyzemark.js` 自己那栏 `markMaxStacks: 1`（甲方 2026-09-30「持续一个回合，无法叠加」）。",

    },
    "psn": {
      mark: "poisonmark",
      basis: "甲方 2026-09-30 那五条改道口径里的「中毒」（原话记在 rocoenergy.js 那段块注释：这五条做成印记行的一层、不占槽）；0.4.178 那份 statusTakeover 本来就有这一行 ⇒ 本轮是**搬家不收窄**（AGENTS §3 的 0.4.129 那一格钉的就是这五条）。",

    },
    "slp": {
      mark: "sleepmark",
      basis: "甲方 2026-10-08 点名的第一条；载体例是他那句「催眠粉」。层数依据 = `sleepmark.js` 自己那栏 `markMaxStacks: 1`（同上，睡眠/麻痹那一档不照百科、照甲方 2026-09-30 的口径）。",

    },
    "tox": {
      mark: "poisonmark",
      basis: "同上：剧毒（tox）与中毒（psn）都落到中毒印记，这条是 0.4.5x 起就在跑的既有口径（旧表里 `tox: \"poisonmark\"`），不是本轮新映射。",

    }
  },

  markFor(statusId) {
    if (!statusId) return null;
    const row = this.rocoStatusMarks[String(statusId).toLowerCase()];
    return row ? row.mark : null;
  }
}
