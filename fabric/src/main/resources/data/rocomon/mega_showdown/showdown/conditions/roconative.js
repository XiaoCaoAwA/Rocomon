{
  name: "Roconative",
  /* ⚠ 本文件的 NATIVE_LEARNSETS 那一段由 packbuild/gen_roco_native_learnsets.py 从
     甲方发来的《全部招式池.md》生成，**别手改**（改数据 = 改文档或改生成器；下一次生成会
     把手改冲掉，这条在铁律 #2 上结过案）。逻辑那半也在这份生成器里。

     第 10 枚系统底座（甲方 2026-10-05「在 cobblemon 战斗系统中那些洛克精灵的特性和技能
     先按照文档给的来写」，AskUserQuestion 选的是**只在原生系统下生效**那一档）：
       闸=开 ⇒ 整条不生效，那 4 格照旧是洛克招 + 聚能（#165/#166/#178/#179 四张指令单不许退化）；
       闸=关 ⇒ 洛克宠的出招盘换成下面这张表里 ≤ 当前等级的招。
     为什么盘要在这里换、而不是把这张表并进 species 的 moves：那 4 格是 Cobblemon 自己
     `moveset_builders/wild.json` 从 levelUpMoves 算的，而我们的 species `moves` 里那几条
     `1:洛克招` 就是它的唯一来源 —— 文档那 40~60 条一旦并进去，1 级盘立刻变混合盘。
     ⚠ 于是留了一格不一致：**详情页 / 图鉴学习表那侧仍显示物种自己存的那套**（那是 Java 侧的
     moveset，这里碰不到）。要它也跟着换是另一次 Java，见 AGENTS §8 #190。

     三条纪律（和其他八枚底座同一套）：
       1. 这里不许出现 this.effectState / this.add —— 这些函数是从 dex 拿到的数据对象上调的，
          不是处理器代理（铁律 #33），上下文全从参数进。
       2. 它**没有 markPolarity** ⇒ 不进 MarkCatalog、不上 chip 行、不发 -sidestart
          （铁律 #22：一条增减行在 Cobblemon 那边固定停 2 秒）。
       3. 每一步都要有判据 —— Node 台 NL 组钉着（闸=开不动 / 闸=关换盘 / 幂等 / PP 不复位 /
          baseMoveSlots 同步 / 键形两种都认 / 表不许空）。 */
  effectType: "SideCondition",

  /* 文档里 `1:` 那一条渠道：slug -> [[等级, 招式id], ...]，保持文档顺序（同等级时谁在前就选谁）。
     ⚠ 键是**名册 slug**（= toID(species.name)，maomao.json 里那行 name="Maomao" ⇒ maomao）。
     真机交出来的物种串是 `maomao` 还是 `cobblemon:maomao` 没在屏上量过 ⇒ nativeFor 两种都认。 */
  NATIVE_LEARNSETS: {
    "daermaodou": [[1,'mist'], [1,'powdersnow'], [1,'protect'], [8,'headbutt'], [9,'lifedew'], [11,'playrough'], [14,'iceshard'], [17,'haze'], [22,'reflect'], [26,'icepunch'], [29,'workup'], [35,'drainingkiss'], [36,'snowscape'], [37,'iciclecrash'], [40,'freezedry'], [45,'dazzlinggleam'], [48,'icebeam']],
    "dingdingemo": [[1,'assurance'], [1,'tailwind'], [6,'scratch'], [8,'protect'], [10,'leechlife'], [13,'pluck'], [20,'bite'], [23,'tickle'], [29,'dualwingbeat'], [30,'wingattack'], [37,'beatup'], [38,'throatchop'], [40,'acrobatics'], [46,'crunch'], [52,'bravebird']],
    "duocaifangfang": [[1,'metalclaw'], [1,'protect'], [1,'recycle'], [4,'quickattack'], [6,'autotomize'], [12,'geargrind'], [21,'swordsdance'], [23,'ironhead'], [28,'magnetrise'], [32,'irondefense'], [34,'focusenergy'], [38,'shiftgear'], [39,'facade'], [50,'recover']],
    "emoding": [[1,'assurance'], [1,'tailwind'], [6,'scratch'], [8,'protect'], [10,'leechlife'], [13,'pluck'], [20,'bite'], [23,'tickle'], [29,'dualwingbeat'], [30,'wingattack'], [37,'beatup'], [38,'throatchop'], [40,'acrobatics']],
    "emolang": [[1,'bite'], [1,'honeclaws'], [1,'leechlife'], [3,'howl'], [6,'protect'], [12,'quickattack'], [18,'healblock'], [22,'beatup'], [25,'powerswap'], [26,'throatchop'], [33,'partingshot'], [34,'nightslash'], [35,'crunch'], [44,'retaliate'], [50,'lashout'], [56,'doubleedge']],
    "huadie": [[1,'furycutter'], [1,'lifedew'], [1,'protect'], [2,'bugbite'], [7,'poisonpowder'], [11,'strugglebug'], [17,'growth'], [20,'irondefense'], [21,'batonpass'], [27,'drainingkiss'], [34,'leechlife'], [35,'aircutter'], [35,'playrough'], [37,'recover'], [40,'bugbuzz'], [45,'quiverdance'], [49,'doubleedge'], [50,'hypervoice'], [56,'moonblast']],
    "jixiefangfang": [[1,'metalclaw'], [1,'protect'], [1,'recycle'], [4,'quickattack'], [6,'autotomize'], [12,'geargrind'], [21,'swordsdance'], [23,'ironhead'], [32,'irondefense'], [34,'focusenergy'], [38,'shiftgear'], [39,'facade'], [50,'recover']],
    "juhuali": [[1,'fairywind'], [1,'growth'], [1,'pound'], [10,'headbutt'], [13,'protect'], [18,'psychoshift'], [27,'drainingkiss'], [34,'haze'], [35,'dazzlinggleam'], [40,'agility'], [41,'playrough'], [49,'batonpass'], [50,'hypervoice'], [56,'moonblast']],
    "lifangren": [[1,'metalclaw'], [1,'protect'], [1,'razorleaf'], [1,'recycle'], [4,'quickattack'], [6,'autotomize'], [12,'geargrind'], [16,'irondefense'], [21,'swordsdance'], [23,'ironhead'], [24,'seedbomb'], [28,'magnetrise'], [28,'powerwhip'], [30,'spikyshield'], [33,'bulletpunch'], [34,'focusenergy'], [38,'shiftgear'], [39,'facade'], [40,'heavyslam'], [41,'leafblade'], [46,'synthesis'], [50,'recover'], [56,'meteormash']],
    "maodouwawa": [[1,'mist'], [1,'powdersnow'], [1,'protect'], [8,'headbutt'], [9,'lifedew'], [11,'playrough'], [14,'iceshard'], [17,'haze'], [22,'reflect'], [26,'icepunch'], [29,'workup'], [32,'lightscreen'], [35,'drainingkiss'], [36,'snowscape'], [37,'iciclecrash'], [40,'freezedry'], [45,'dazzlinggleam'], [48,'icebeam']],
    "maomao": [[1,'furycutter'], [1,'lifedew'], [1,'protect'], [2,'bugbite'], [7,'poisonpowder'], [11,'strugglebug'], [17,'growth'], [21,'batonpass'], [27,'drainingkiss'], [34,'leechlife'], [35,'playrough'], [37,'recover'], [40,'bugbuzz'], [49,'doubleedge'], [50,'hypervoice']],
    "papa": [[1,'furycutter'], [1,'lifedew'], [1,'protect'], [2,'bugbite'], [7,'poisonpowder'], [11,'strugglebug'], [17,'growth'], [20,'irondefense'], [21,'batonpass'], [27,'drainingkiss'], [34,'leechlife'], [35,'playrough'], [37,'recover'], [40,'bugbuzz'], [49,'doubleedge'], [50,'hypervoice']],
    "xueyingwawa": [[1,'magicalleaf'], [1,'mist'], [1,'powdersnow'], [1,'protect'], [8,'headbutt'], [9,'lifedew'], [10,'ingrain'], [11,'playrough'], [14,'iceshard'], [17,'haze'], [18,'icywind'], [20,'strengthsap'], [22,'reflect'], [26,'icepunch'], [26,'yawn'], [29,'workup'], [32,'chillyreception'], [32,'lightscreen'], [35,'drainingkiss'], [36,'snowscape'], [37,'iciclecrash'], [40,'freezedry'], [40,'icebeam'], [42,'gigadrain'], [45,'dazzlinggleam'], [48,'growth'], [54,'moonblast'], [56,'auroraveil']],
    "xueyuanguagua": [[1,'pound'], [1,'protect'], [4,'nastyplot'], [7,'machpunch'], [13,'swordsdance'], [16,'vacuumwave'], [19,'workup'], [23,'focusenergy']],
    "yajiji": [[1,'howl'], [1,'tackle'], [6,'tailslap'], [8,'protect'], [10,'roost'], [12,'furyattack'], [21,'nobleroar'], [25,'roar'], [28,'facade'], [34,'focusenergy'], [35,'honeclaws'], [38,'bodyslam'], [39,'agility'], [44,'doubleedge'], [50,'lastresort']]
  },

  /* 闸=开时钉回的那一份：slug -> 这只宠 species 等级渠道里那批**洛克招**的 id，按物种文件里的顺序。
     这一段由 packbuild/gen_roco_disk_pin.py 现扫 species 写进来（**别手改、也别在这条链里生成**：
     那条链跑的时候物种文件还没写出来）。判"是不是洛克招"吃的是招式文件自己带不带 rocoSkill 字段，
     不抄名单 ⇒ 名册一改它就跟着缩（沙盒那条"两份集合相等"钉着）。 */
  ROCO_DISK: {
    "daermaodou": ["fangyu", "fengchuixue", "shuangjiang"],
    "dimo": ["zhexianchongji", "hongguangchongji", "guangren", "tianguang"],
    "dingdingemo": ["chengfeng", "mozua"],
    "dongyuque": ["lianglianzengxiao", "zhuoji"],
    "duocaifangfang": ["fangyu", "xiedou", "gangqianzhihuan"],
    "emoding": ["chengfeng", "mozua"],
    "emolang": ["bianfu", "siyao", "tanlan"],
    "huadie": ["zhezhen", "shixin", "chongci", "meihuo"],
    "jixiefangfang": ["fangyu", "xiedou", "gangqianzhihuan"],
    "juhuali": ["pengzhua", "fangyu"],
    "lanniao": ["lianglianzengxiao", "zhuoji"],
    "lifangren": ["xiedou", "gangqianzhihuan", "yingchao", "guangbo"],
    "maodouwawa": ["fangyu", "fengchuixue", "shuangjiang"],
    "maomao": ["zhezhen", "shixin", "chongci", "meihuo"],
    "papa": ["zhezhen", "shixin", "chongci", "meihuo"],
    "xuerongniao": ["zhuoji", "xianfazhiren", "fuchongmengji", "shuangjiang"],
    "xueyingwawa": ["fangyu", "fengchuixue", "shuangjiang"],
    "xueyuanguagua": ["fangyu", "luoxing"],
    "yajiji": ["mengliezhuangji", "niehechuandi", "xuanzhuantuji", "fangyu"]
  },

  /* 成员 id -> 本体 id 的对照（0.4.171 形态并进本体，账在 packbuild/roco_forms.py）。
     为什么 JS 侧也要这一本：Showdown 的 Pokemon 上**没有 aspect 这一栏**，而 `pokemon.species`
     交出来的那一串到底是 `huadie` 还是带形态名的形（官方 `pikachu.json` 的进化结果写的是
     `"raichu alolan"` 那种"物种 + 空格 + 形态"）—— 屏上还没量过。两种拼写都必须落到同一条家族的盘，
     否则查不到就是**静默不钉盘**（闸=开时那四格被原生招顶掉，#192/#166 那两张单当场作废）。
     这一段由 packbuild/gen_roco_disk_pin.py 从那张表写进来，别手改。 */
  FORM_ALIAS: {
    "dongyuque": "dongyuque",
    "dongyuquechun": "dongyuque",
    "dongyuquedong": "dongyuque",
    "dongyuqueqiu": "dongyuque",
    "dongyuquexia": "dongyuque",
    "guoshilifangren": "lifangren",
    "huadie": "huadie",
    "huadiemiaomiao": "huadie",
    "huadiepingchang": "huadie",
    "huadieqilihua": "huadie",
    "huadieyoumingyan": "huadie",
    "lanniao": "lanniao",
    "lanniaochun": "lanniao",
    "lanniaodong": "lanniao",
    "lanniaoqiu": "lanniao",
    "lanniaoxia": "lanniao",
    "lifangren": "lifangren",
    "shuilingxueyingwawa": "xueyingwawa",
    "xuerongniao": "xuerongniao",
    "xuerongniaochun": "xuerongniao",
    "xuerongniaodong": "xuerongniao",
    "xuerongniaoqiu": "xuerongniao",
    "xuerongniaoxia": "xuerongniao",
    "xueyingwawa": "xueyingwawa",
    "yajiji": "yajiji",
    "yajijidengyidengya": "yajiji",
    "yajijijijiya": "yajiji",
    "yajijijingshi": "yajiji",
    "yajijipengsong": "yajiji",
    "yajijiqilaiya": "yajiji",
    "yajijiranleya": "yajiji"
  },

  /* 「只在 cobblemon 那一栏」那 71 条**原生**招（看穿 / 打完就脱离 / 高先手 / 命中·躲避 四族）。
     为什么要在 JS 里再摊一份：那批招住在 MSD 那**一份** `data/moves.js` 里（没有"每条一枚 .js"），
     所以归属那条通道 `rocoBattleSide` 天生长不到它们身上 —— Java 侧读的是
     `data/rocomon/native_sides.json`（`RocoNativeSides`，三个获取口 + 详情页那一屏），
     而**盘**是这颗底座建的：甲方 2026-10-12「cobblmon 有的技能**全部**给学院呱呱、1 级就会全部」
     把那 71 条也写进了它的等级渠道 ⇒ 开着玩法时 builder 会把它们挑上四格，Java 那三个口拦不到
     （它们不是"带进来"的，是物种自己带的）。⇒ 「区分哪些可以一起哪些不可以」要在盘上落地，
     只有这一格能摘。名单与那张 JSON 是**同一次解析**（`gen_roco_native_sides.classify`），
     不留第二份手抄（铁律 #2/#38）。 */
  NATIVE_VANILLA: ["accelerock", "allyswitch", "aquajet", "babydolleyes", "banefulbunker", "batonpass", "bide", "bulletpunch", "burningbulwark", "chillyreception", "coil", "craftyshield", "detect", "doubleteam", "endure", "extremespeed", "fakeout", "feint", "firstimpression", "flash", "flipturn", "followme", "glaiverush", "gravity", "helpinghand", "honeclaws", "iceshard", "iondeluge", "jetpunch", "kinesis", "kingsshield", "leaftornado", "machpunch", "magiccoat", "matblock", "maxguard", "minimize", "mirrorshot", "mudbomb", "muddywater", "mudslap", "nightdaze", "obstruct", "octazooka", "partingshot", "powder", "protect", "quickattack", "quickguard", "ragepowder", "revivalblessing", "sandattack", "shadowsneak", "shedtail", "silktrap", "smokescreen", "snatch", "spikyshield", "spotlight", "suckerpunch", "sweetscent", "telekinesis", "teleport", "thunderclap", "upperhand", "uturn", "vacuumwave", "voltswitch", "watershuriken", "wideguard", "zippyzap"],

  /* 这只宠在换盘表里的那一段；查不到返回 null（不抛、也不给空数组冒充"查到了"）。 */
  /* 物种串 -> 名册 slug。真机交回来的可能是 `maomao`，也可能是 `cobblemon:maomao`
     （这一格我从没在屏上量过到底是哪一种）=> 两种都认。
     整个底座只认这一支算式：模板里 nativeFor 原来被**复制了两遍**（JS 对象字面量里
     同名后一个盖掉前一个，行为没变但读起来像两套），pinDisk 里又内联写了第三遍 =>
     同一个键三份算式早晚漂（铁律 #38），抽成一颗，谁要 slug 都调它。
     最后那一步 `FORM_ALIAS` 是把形态那一串折回本体（一家一份盘），键不在表里就原样交回。 */
  slugKey(pokemon) {
    const raw = String((pokemon && pokemon.species) || "");
    const bare = raw.indexOf(":") >= 0 ? raw.slice(raw.lastIndexOf(":") + 1) : raw;
    const key = bare.toLowerCase().replace(/[^a-z0-9]/g, "");
    return this.FORM_ALIAS[key] || key;
  },

  /* 这只宠在换盘表里的那一段；查不到返回 null（不抛、也不给空数组冒充"查到了"）。 */
  nativeFor(pokemon) {
    const hit = this.NATIVE_LEARNSETS[this.slugKey(pokemon)];
    return hit && hit.length ? hit : null;
  },

  /* 挑法与 Cobblemon 自己那份 wild.json 同口径：第一格给等级最高的**攻击招**（last_offensive），
     其余三格按等级从高到低补（last_levelup）。等级相同的不重排 —— 文档顺序就是它的顺序。 */
  pickSlots(battle, pokemon, list) {
    const lv = pokemon.level || 1;
    const pool = [];
    const seen = {};
    for (const it of list) {
      const level = it[0], id = it[1];
      if (level > lv || seen[id]) continue;
      const m = battle.dex.moves.get(id);
      /* 引擎查不到就跳过这一条：宁可那一格空着，也不要拿一条不存在的招冒充（换盘之后
         还要按 id 去查 maxpp，写死的数会和真招对不上）。 */
      if (!m || !m.exists) continue;
      seen[id] = true;
      pool.push({ level: level, id: id, name: m.name, pp: m.pp > 0 ? m.pp : 5,
                  target: m.target || "normal", category: m.category || "Status" });
    }
    /* Array.prototype.sort 在 V8 里是稳定的 ⇒ 等级相同的那几条保持文档顺序。 */
    pool.sort((a, b) => b.level - a.level);
    const out = [];
    const off = pool.find((e) => e.category === "Physical" || e.category === "Special");
    if (off) out.push(off);
    for (const e of pool) {
      if (out.length >= 4) break;
      if (out.indexOf(e) < 0) out.push(e);
    }
    return out.slice(0, 4);
  },

  slotOf(e) {
    return {
      move: e.name, id: e.id, pp: e.pp, maxpp: e.pp, target: e.target,
      disabled: false, disabledSource: "", used: false,
    };
  },

  idsOf(slots) {
    return (slots || []).map((s) => (s && s.id) || "").join(",");
  },

  /* 唯一对外那一格：出招请求建出来之前调一次。不是洛克宠 ⇒ 一个字都不动。
     两种闸位**都要**管盘（甲方 2026-10-05「记得分类技能机学习和升级显示技能，不要 1 级就显示全部
     技能」把原生等级招写进了 species，而 `LAST_LEVELUP` 取"≤等级里最高那条" ⇒ 不钉住的话
     开着洛克系统时那四格会被原生招顶掉，#165/#166/#178/#179 四张指令单当场作废）：
       · 闸=开 ⇒ 钉回这只宠自己那批洛克招（ROCO_DISK，由 gen_roco_disk_pin.py 现扫 species 写），
                 再把**只在 cobblemon 那一栏**（side=vanilla）的那批摘掉。
       · 闸=关 ⇒ **盘厘样交回引擎 builder**，只把任何一格都不该留的 side=roco 摘掉
                 （0.4.223 B 案：这一支以前走混盘，而混盘读的是另一本账 ⇒ 战斗盘与技能栏对不上）。
     甲方 2026-10-06 定的是「合适的洛克技能可以在 cobblemon 和洛克战斗系统中正常显示和使用，
     不符合的…只有开启洛克系统才会技能栏才会显示」⇒ 关着时**不再整盘换掉**（旧那档会把合适的
     洛克招一起挤走），改成混合；而**归属一律读招式文件自己那一行 `rocoBattleSide`**，不抄名单。
     ⚠ **摘除从 2026-10-12 起两侧对称**（甲方那句「做好区分哪些可以一起哪些不可以放共同池里」）：
     开侧以前一条都不摘，因为那时盘上只会是 ROCO_DISK 那几条洛克招、没有归栏招的格子。
     现在学院呱呱的原生全量被写进等级渠道（`ALL_NATIVE_AT_1`）⇒ 开侧也可能读到那 71 条
     「只在 cobblemon 那一栏」的招（守住 / 掷泥 那一族），只在三个获取口挡 = **区分没落到盘上**。
     两侧传的档必须不同（`"vanilla"` / `"roco"`）：写成同一个就是有一侧恒不生效。 */
  applyDisk(battle, pokemon) {
    if (!pokemon || !pokemon.moveSlots || !pokemon.moveSlots.length) return;
    const en = this.enOf(battle);
    if (!en || !en.rocoMon(pokemon)) return;
    if (en.rocoOn() !== false) {
      this.pinDisk(battle, pokemon);
      this.stripDisk(battle, pokemon, "vanilla");
      return;
    }
    /* 0.4.223 B 案：这里**不调 mixDisk**。混盘读的是另一本账（NATIVE_LEARNSETS
       那几条文档档，而技能栏 / 出招盘读 species 等级渠道那几百条）⇒ 两本账不同源，
       每回合都把盘换成另一组 = 战斗里那四格与技能栏对不上（甲方「学院瓜瓜的
       技能没有修复」→ B 案，见 docs/handoff/21-xueyuanguagua-disk-sync-report.md）。
       关着时盘交回引擎 builder，只摘 side=roco；mixDisk 方法体**保留当取证、
       零调用方**（不删文件、不留第二本账）。 */
    this.stripDisk(battle, pokemon, "roco");
  },

  /* 闸只读一次、三种结果分得清：null = 那座桥没装上（宁可不碰盘），true/false 才是两种闸位。
     判定口径全在 rocoenergy 那一份里，这里不写第二份（铁律 #38）。 */
  enOf(battle) {
    const en = battle && battle.dex && battle.dex.conditions.get("rocoenergy");
    if (!en || !en.exists) return null;
    if (typeof en.rocoOn !== "function" || typeof en.rocoMon !== "function") return null;
    return en;
  },

  /* 钉回洛克盘：只认 ROCO_DISK 里那份 id 顺序（就是物种文件里那批洛克招的排法）。
     表里没有这只（44 只没有文档出处的）⇒ 不碰：它们等级渠道里本来就没有原生招，钉不钉同一个结果。

     ⚠ **只在盘上一条洛克招都没有时才钉**（甲方 2026-10-09 真机：他在换招屏把迪莫换成
     透射 / 蓄能焰袭 / 闪光冲击 / 脉冲光线，进战斗第一件事就被这里顶回 折线冲击 / 虹光冲击 / 光刃 / 天光
     —— 他那句「切换技能后不生效」就是这一格，而截图里那四条**全是洛克招**）。
     这颗要治的病长在**建盘那一刻**：`DefaultMovesetBuilder` 的 slot2..4 走 `last_levelup`
     （javap 现读 = 取等级最高那条），而我们 118 条洛克招全挂在 1 级 ⇒ 0.4.139 把原生等级招
     写进 species 之后，新建那只宠的四格会被原生四条整个顶掉。
     ⇒ 那一档的形状是「盘上 **0** 条洛克招」，而玩家自己换进来的那盘**至少有一条**
     ⇒ 两条就此分得开，不用新增第二本账（判定读的还是 `rocoenergy.isRocoMove` 那唯一一处）。
     ⚠ 分不开的那一格如实记在这儿：玩家把四格**全部换成原生招**时这里仍会钉回来 ——
     JS 侧看不见「这盘是谁点的」（`moveSlots` 与 `baseMoveSlots` 两种来源同形），
     要彻底分开得把这件事挪到建盘那颗 `DefaultMovesetBuilder` 上（Java，动三处清单）。 */
  pinDisk(battle, pokemon) {
    const want = this.ROCO_DISK[this.slugKey(pokemon)];
    if (!want || !want.length) return;
    const en = this.enOf(battle);
    if (!en) return;
    for (const s of pokemon.moveSlots) {
      /* ⚠ 聚能那一格**不算**「玩家选的洛克招」（2026-10-13 量的，台子与真机不同序那一族）：
         `scripts/pokemon.js` 第 13 行 `cond.installBothSides`（rocoenergy → `ensureJueneng`
         往盘尾**推一条 jueneng**）排在第 59 行 `nv.applyDisk` **之前**，而 `jueneng.js` 身上写着
         `rocoEnergy: 0` + `rocoBattleSide: "both"` ⇒ `isRocoMove` 认它是洛克招 ⇒ 这一句每次
         都早退在我们自己塞的那条上，#105 那张钉盘在真机上一次都没钉过。
         判的是「这条**不是我们塞的**」而不是「盘上有没有洛克招」，所以玩家换进来的那条洛克招
         照旧留得住（上面那段甲方 10-09 的口径一个字没退）。 */
      if (!s || !s.id || s.id === "jueneng") continue;
      if (en.isRocoMove(battle.dex.moves.get(s.id))) return;
    }
    /* ⚠ 不足四格要补满（甲方 2026-10-13「修学院呱呱技能错乱」）：那只被点名灌了「全部普通招 +
       全部洛克招」（他 10-12 那句「1 级就会全部」），钉盘的来源变成 ROCO_DISK 里那**两条**百科
       1 级格 ⇒ 旧形状交回的是两格盘，屏上就是"四格变成两格"。补的只有 `both` 那一档（关着时在盘上、
       开着时也该在的那些），归栏（vanilla）与只能洛克（roco）都不许占格 ⇒ 「分技能池」在开闸这一侧
       同样是结构上的，不靠后面那次 stripDisk 兜。挑法读的是 pickSlots（与关闸那一支同一个出处），
       表里没有这只 ⇒ nativeFor 交回 undefined ⇒ 不补，不替它发明招。 */
    const dex = battle && battle.dex;
    const list = dex ? this.nativeFor(pokemon) : null;
    const next = want.slice();
    if (list && next.length < 4) {
      for (const e of this.pickSlots(battle, pokemon, list)) {
        if (next.length >= 4) break;
        if (this.sideOf(dex, e.id) !== "both") continue;
        if (next.indexOf(e.id) < 0) next.push(e.id);
      }
    }
    if (this.idsOf(pokemon.moveSlots) === next.join(",")) return;
    const spent = {};
    for (const s of pokemon.moveSlots) if (s && s.id) spent[s.id] = s.pp;
    const slots = [];
    for (const id of next) {
      const e = battle.dex.moves.get(id);
      if (!e || !e.name) continue;
      const s = this.slotOf(e);
      if (spent[id] !== undefined) s.pp = spent[id];
      slots.push(s);
    }
    if (!slots.length) return;
    pokemon.moveSlots = slots;
    if (pokemon.baseMoveSlots) pokemon.baseMoveSlots = slots.map((s) => Object.assign({}, s));
  },

  /* 关掉洛克玩法时的那一份盘（甲方 2026-10-06 圈的第二档）：
       第 1..k 格 = 这只宠自己那批洛克招里 **通道为 both**（"两边通用"）的，按 ROCO_DISK 的顺序；
       第 k+1..4 格 = 文档给的那段原生招里 ≤等级、且同样不是 side=roco 的，按 pickSlots 那套挑法补满。
     两个"一本账"含糊不得：
       · 洛克那半读的是 ROCO_DISK（= species 等级渠道里那批洛克招，gen_roco_disk_pin.py 现扫写的），
         不在这里抄第二份名单；
       · 归属读的是招式文件自己那一行 `rocoBattleSide`（缺省 both）⇒ 别人自制的招自己声明就生效。
     表里没有这只（45 只没有文档出处）⇒ 直接返回，让它走下面 stripDisk 那一支（只摘不补，
     没有出处就不替它发明招）。 */
  mixDisk(battle, pokemon) {
    const dex = battle && battle.dex;
    if (!dex) return;
    const list = this.nativeFor(pokemon);
    if (!list) return;
    const own = this.slugKey(pokemon);
    const want = [];
    for (const id of (this.ROCO_DISK[own] || [])) {
      if (want.length >= 4) break;
      if (this.sideOf(dex, id) === "roco") continue;      /* 只能洛克那一档 ⇒ 关着时不上盘 */
      const e = dex.moves.get(id);
      if (!e || !e.exists) continue;                       /* 引擎查不到就跳过，不拿假招占格 */
      want.push(id);
    }
    for (const e of this.pickSlots(battle, pokemon, list)) {
      if (want.length >= 4) break;
      if (this.sideOf(dex, e.id) === "roco") continue;
      if (want.indexOf(e.id) < 0) want.push(e.id);
    }
    if (!want.length) return;
    const next = want.join(",");
    /* 幂等：这颗挂在每帧都会走的链上，已经是目标盘就直接返回 ——
       不然每回合重排一次，而且下面那笔 PP 搬家会把花掉的 PP 复位成满的。 */
    if (this.idsOf(pokemon.moveSlots) === next) return;
    const spent = {};
    for (const s of pokemon.moveSlots) if (s && s.id) spent[s.id] = s.pp;
    const slots = [];
    for (const id of want) {
      const s = this.slotOf(dex.moves.get(id));
      if (spent[id] !== undefined) s.pp = spent[id];       /* 换盘不是回血 */
      slots.push(s);
    }
    pokemon.moveSlots = slots;
    /* baseMoveSlots 必须跟着换：sim/pokemon.js 的 clearVolatile 换场时**无条件**拿它复位技能格，
       只挪一本账 = 换一次人打回另一套（0.4.92 传动那条判据量的同一种死法）。 */
    if (pokemon.baseMoveSlots) pokemon.baseMoveSlots = slots.map((s) => Object.assign({}, s));
  },

  /* 摘的依据只有一条：招式文件自己那一行归属通道 == **传进来的那一档**（名单不抄在这里，别人自制的
     招自己写上同一个值一样会被摘）。缺省 = both = 两套系统都留着。
     ⚠ `bad` 只认 "roco" / "vanilla" 两种值，别的（漏传、拼错）一律整条不摘 —— 这一颗现在被两侧
     各调一次，把"读不到"当成"要摘"就是往对面那一侧的正常招上开刀（宁可不摘）。
     ⚠ 摘到一条不剩是非法的（引擎的 moveSlots 至少一格），那种盘原样留着 —— 宁可不摘。 */
  stripDisk(battle, pokemon, bad) {
    const dex = battle && battle.dex;
    if (!dex) return;
    const want = bad === "roco" || bad === "vanilla" ? bad : null;
    if (!want) return;
    const keep = [];
    for (const s of pokemon.moveSlots) {
      if (!s || !s.id) { keep.push(s); continue; }
      if (this.sideOf(dex, s.id) === want) continue;
      keep.push(s);
    }
    if (!keep.length || keep.length === pokemon.moveSlots.length) return;
    pokemon.moveSlots = keep;
    /* 两本账一起挪，理由与上面那条相同（clearVolatile 拿 baseMoveSlots 复位）。 */
    if (pokemon.baseMoveSlots) pokemon.baseMoveSlots = keep.map((s) => Object.assign({}, s));
  },

  /* 归属通道只有一个读法：招式数据上那行字符串，缺省 both。
     查不到招式 / 值写错（比如 "Roco" 大写、多个空格）⇒ 一律按 both 处理：
     宁可多留一条招在盘上（打了最多是没效果），也不要把一条正常招静默变没 —— 与 RocoScripts
     那条正则的口径一致（只认小写下划线，认不上就是不写）。 */
  sideOf(dex, id) {
    if (!dex || !id) return "both";
    const key = String(id).toLowerCase().replace(/[^a-z0-9]/g, "");
    const md = dex.moves.get(key);
    const v = md && md.rocoBattleSide;
    if (v === "roco" || v === "vanilla") return v;
    /* 读不到通道再问这一格：那 71 条原生招没有自己的 .js，通道长不到它们身上（注释在上面）。
       顺序含糊不得 —— **通道赢**：哪天那批招里有一条被改写出 `rocoBattleSide`，按它说的算，
       不在这里抄一份"我以为它是 vanilla"。 */
    return this.NATIVE_VANILLA.indexOf(key) >= 0 ? "vanilla" : "both";
  },

  /* 底座不发 -sidestart、不上 chip 行（没有 markPolarity）—— 铁律 #22 那本账。 */
}
