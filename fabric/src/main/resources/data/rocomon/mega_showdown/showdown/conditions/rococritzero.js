{
  name: "Roco Crit Zero",
  /* 洛克王国没有暴击（甲方 2026-09-29 拍板：命中/闪避/暴击三概念整体移除）。
     做法是把暴击钉在引擎接缝上，而不是逐个招式改数据。两条一起才封死：
       onModifyCritRatio -> 0   掐掉所有"按暴击率掷骰"的招（sim/battle-actions.js:
                             critRatio = runEvent("ModifyCritRatio", ...);
                             if (critRatio) crit = randomChance(1, critMult[critRatio])）
       onCriticalHit     -> 0   掐掉 willCrit（必暴击）那类压根不掷骰的招
     于是那 25 个高暴击招、13 个防暴击特性、7 个暴击道具全部当场空转，一条数据都不用动。

     和 rocoenergy 同一套「系统底座」口径：不发 -sidestart 文字、不进印记名册、
     不参与极性互斥，玩家看不见它，只有战斗结果不一样。 */
  effectType: "SideCondition",

  installBothSides(battle, source) {
    /* addSideCondition 必须要 source（引擎抛 "setting sidecond without a source"），
       所以和 rocoenergy 一样把触发它的那只精灵传进去。 */
    for (const side of battle.sides) {
      if (side && !side.sideConditions.rococritzero) side.addSideCondition("rococritzero", source);
    }
  },

  onModifyCritRatio() {
    return 0;
  },

  /* 只归零暴击率拦不住"必暴击"那类招（冰息/诡胁/惊异一击…）：
     moveHit.crit = move.willCrit || false 这一步根本不看 critRatio。
     总闸是紧随其后的那一句
       if (moveHit.crit) moveHit.crit = runEvent("CriticalHit", target, null, move)
     真机台实测（Node 台 CR 组）：不写这条时冰息 8/8 仍判暴击，写了之后 0/8。 */
  onCriticalHit() {
    return 0;
  },
}
