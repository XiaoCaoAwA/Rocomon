{
  name: "Qiushou",
  /* 秋收（洛克王国世界 skill_000199，果实立方人 = 立方人 lifangren 的 guoshi 形态）：
     百科原文「处于草系环境中时，机械系技能威力+50%。」
     ⚠ name 必须 ASCII 且 toID(name) == 文件名（和铁律 #6 对条件那条同一条口径）：
        Cobblemon 拿它掏 `cobblemon.ability.<id>` 这类键，中文名会被掏成空串。 */
  num: -20261013,
  rating: 4,
  desc: [
    "Qiushou (Roco Kingdom, skill_000199): while this Pokemon is standing on a grassland biome,",
    "its Mechanical-type moves get +50% power.",
    "\"Grass environment\" is read from the world (the #cobblemon:is_grassland biome tag), pushed into",
    "the Showdown realm by the same bridge the battle-system switch uses; the type check accepts both",
    "spellings (rocomachine / steel) so the two systems agree.",
  ],
  shortDesc: "In a grassland biome: Mechanical (and Steel) moves gain +50% power.",
  rocoBattleSide: "both",  /* 只读世界侧那一个布尔（草系环境 = #cobblemon:is_grassland，由 RocoGateSync 那座桥递进 JS）+ 乘自己那一笔威力；能量定价/在册印记/萌化三本洛克的账一本都不摸 ⇒ 两种玩法同一句效果、介绍也不换第二句 */

  flags: { failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1, failskillswap: 1, cantsuppress: 1 },

  /* 「草系环境」为什么读**世界**而不是自造一条 terrain（这一格先量后写，旧备忘被现量推翻过）：
       ① 我们自造一份场地条件技术上挂得上（`field.setTerrain` 只 `dex.conditions.get`、不问 effectType，
          `_probe/gw_env_seam_probe.js` A 组量到），但**没有任何一条洛克招会去开它** ⇒ 秋收一辈子不触发；
       ② 官方那条 `grassyterrain` 借不得 —— 它自己的 `onBasePower` 当场生效（草招 ×1.5 + 回合末回血），
          借它就是把原生规则拉进洛克场次 = 动原生对局（红线）；
       ③ 而「草系环境」在 MC 世界里本来就有出处：`#cobblemon:is_grassland` 那份标签文件在 `cb.jar` 里
          真存在（`data/cobblemon/tags/worldgen/biome/is_grassland.json`）⇒ 判据源不自造。
     通道 = `RocoGateSync` 每场推的那一行 `>eval globalThis.__gbRocoGrass=…`（与 0.4.120 那座桥同一条），
     ⚠ 判定只问 `rocoenergy.rocoGrass()` 那一颗函数，**不许**在这份文件里再读一次那个全局（第二本账必漂）。
     ⚠ 桥断 ⇒ 交回 false = 少给一次收益，不凭空多给（那颗布尔的默认值故意站「不是」那一侧）。
     ⚠ 这颗特性**故意不问洛克玩法那颗闸**：它一本洛克的账都不摸（只读世界 + 招式系别），
        给它补一句问闸就是占位实现 —— 沙盒 ABR 那条反向判据管的就是这一格，Node 台 ABE 的
        `WORLD` 那一桶钉的是「读世界布尔、但不问闸」。 */
  grassland(battle) {
    if (!battle || !battle.dex) return false;
    /* 两路「草系环境」，任一成立就算（词条说的是状态条件，不是单一来源）：
       ① 世界侧那座桥（RocoGateSync 推的 __gbRocoGrass = 群系 ∈ 草原相关四标签）——
          判定只问 rocoenergy.rocoGrass() 一个出处，不许自己再读那个全局（铁律 #38）。
       ② 甲方 2026-10-13「青草场地能触发秋收」：场上开着青草场地（grassyterrain）也算。
          ⚠ 这一路问的是引擎官方 getter `field.isTerrain("grassyterrain")`（现读 sim/field.js：
            `this.terrain` + setTerrain/clearTerrain/isTerrain；grassyterrain 是 MSD moves.js:8130
            一条真招、abilities.js 也会开它 ⇒ 场上真会有这个 id），**不自己记场地**（第二本账必漂）。
          ⚠ 与「不自造 terrain」那条旧口径不冲突：旧口径说的是不**开**一条自造场地（没有招会去开
            ⇒ 恒不触发）；这一路是**读**官方那条已存在的场地，判据源是引擎自己的。 */
    const env = battle.dex.conditions.get("rocoenergy");
    const byBiome = !!(env && env.exists && typeof env.rocoGrass === "function" && env.rocoGrass());
    const byField = !!(battle.field && typeof battle.field.isTerrain === "function"
                       && battle.field.isTerrain("grassyterrain"));
    return byBiome || byField;
  },

  /* 缝 = BasePower（sim/battle-actions.js:2093 runEvent("BasePower", source, target, move, basePower)）：
     参数顺序 (basePower, attacker, defender, move)、在**攻方**的 handler 上命中、chainModify 真乘进最终伤害
     （与 0.4.107 那条「能量问特性」同一批量的，_probe/gw_ability_seams.js 里量的是同一条缝）。 */
  onBasePower(basePower, attacker, defender, move) {
    if (!attacker || !move || move.category === "Status") return;
    if (basePower <= 0) return;        /* 威力还没定那一档（聚能那条本来就是 0）不在这一格里 */
    const battle = attacker.battle || this.battle;
    if (!this.effect.grassland(battle)) return;
    /* 「机械系」两形都认：洛克的 rocomachine 与它孪生的原生 steel —— 只认一边就是 0.4.216
       那条「免疫只判了一半」的同一种病（这颗归 both，两套玩法里都有机械系招要打）。
       键形归一化只用来**放宽识别**（真机 getTypes 交出来 Camel 还是小写没量过，0.4.121 同一条），
       不用来比对。 */
    const t = String(move.type || "").toLowerCase().replace(/[^a-z0-9]/g, "");
    /* 甲方 2026-10-13「秋收和安眠特性没有汉化（对战播报）」：lang 那三条键一早就在
       （cobblemon.ability.qiushou / .desc / .battle.ability.qiushou，三份拷贝 md5 一致），
       而引擎**不会**为 onBasePower 的 chainModify 自动补一句 -ability（探针 Q1：0 行）
       ⇒ 屏上连英文那句都没有。缝与 zhuomicang.js:94 同一条：`-ability` 注册成
       AbilityInstruction，体内无条件走 broadcastAbility → battleLang("ability.generic",
       第1段那只的名字, 第3段原文) ⇒ 屏上「果实立方人的特性发动了！」（零 Java）。
       ⚠ 这一句排在系别判定**之后**：判不中的那一发什么都不该播（「有草就白播一句」
          就是谎报，与 chainModify 那一边同一个门）。 */
    this.add("-ability", attacker, "特性发动了");
    if (t !== "rocomachine" && t !== "steel") return;
    return this.chainModify(1.5, 1);
  },
}
