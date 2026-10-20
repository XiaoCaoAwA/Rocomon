{
  name: "Roco Drive",
  /* 传动底座（#24 / 词条 1033，甲方 2026-10-03 定「回合开始时位移、位移留着、线性回绕」）。
     这不是印记：没有 markPolarity ⇒ RocoScripts 那条「按 markPolarity 现扫」的通道不登记它，
     Java 侧 MarkCatalog.tracks 也就不会为它打行；它既不上 chip、也不发 -sidestart
     （铁律 #22：一条 -sidestart 在 Cobblemon 那边固定停 2 秒）。第七枚系统底座，装法照
     rocomarkfollow / rocochart：scripts/pokemon.js 的 getMoveRequestData 在第一份 request
     生成之前挂两侧；首发那一回合的 BeforeTurn 早于安装，所以回合 1 是原序，回合 2 起才走 —— 和
     词条 1033「回合开始时……向下移动」读得通（回合 1 的"回合开始"就是入场那一刻，还没位移）。

     号位 seam 全部读回来的行号（`_probe/sdmsd120/sim/`）：
       pokemon.js:121-122   moveSlots / baseMoveSlots 是同一份数据的两本账
       pokemon.js:283       getMoveRequestData() 用 this.moveSlots 现拼（屏上第几格=数组第几个）
       side.js:364-367      chooseMove("move N") 读 request.moves[N-1].id ⇒ 客户端点"1"就是这一格
       pokemon.js:1114      clearVolatile 里 `moveSlots = baseMoveSlots.slice()` **无条件**，换场会冲
       battle.js:2398-2399  `case "beforeTurn": this.eachEvent("BeforeTurn")` ⇒ 回合起手逐只在场宠一次
       battle.js:727        "BeforeTurn" 是**不加前后缀**的白名单 ⇒ 侧条件 onBeforeTurn(pokemon) 会被调到

     ⇒ 位移必须同步动**两份**数组（否则换场 reset 把位移冲掉），且跳过聚能格
        （rocoenergy.ensureJueneng 挂在 moveSlots 尾，第 5 slot，不在洛克的"号位"讨论里）。

     位移量：本方在场宠当前 moveSlots 里所有招的 rocoDrive **求和** mod 号位数（非聚能那几格的条数）。
     词条 1033「该效果可叠加」——百科写法是"招式带 X"，两条传动合起来就是位移 (X1+X2)，
     不是各走各的（那样两条传动各挪各的会撞车，且号位判定 basePowerCallback 拿到的是"当前"位置、
     不是"原位置"，撞车之后哪条落在 1 号位就变成不确定的）。求和之后整段 array 一次旋转，
     两条都在场时也算得清谁在第 1 格。

     方向："向下移动" 按甲方 10-03 选的线性回绕就是**数组下标增加**（第 4 格绕回 1 号位），
     即 newArr[j] = oldArr[(j - shift + n) % n]。测试里 xiedou(传动1) 打头 4 格，位移 1 之后
     应为 splash,xiedou,tackle,growl —— 这一条就是这个方向的指纹。 */
  effectType: "SideCondition",

  /* 只算玩家招（跳过聚能）的 rocoDrive 之和。招式本体在 dex 里查：moveSlots 只存 id。 */
  driveTotal(pokemon) {
    if (!pokemon || !pokemon.moveSlots) return 0;
    const dex = pokemon.battle.dex;
    let t = 0;
    for (const s of pokemon.moveSlots) {
      if (!s || s.id === "jueneng") continue;
      const mv = dex.moves.get(s.id);
      if (mv && typeof mv.rocoDrive === "number") t += mv.rocoDrive;
    }
    return t;
  },

  /* 一次旋转：跳过聚能格，把剩下的 m 格整段右移 shift（线性回绕）。
     两份数组用**同一份下标表** —— 因为 rocoenergy 是 push 到 moveSlots/baseMoveSlots 两条尾巴，
     所以非聚能那几格的下标在两处一致；哪天聚能不再挂尾，这里就要跟着 base 自己那一份 idxs。 */
  rotate(pokemon, shift) {
    const slots = pokemon.moveSlots;
    if (!slots) return;
    const idxs = [];
    for (let i = 0; i < slots.length; i++) {
      if (slots[i] && slots[i].id !== "jueneng") idxs.push(i);
    }
    const m = idxs.length;
    if (m < 2) return;
    const s = ((shift % m) + m) % m;
    if (s === 0) return;
    const base = pokemon.baseMoveSlots;
    const old = idxs.map((i) => slots[i]);
    const oldBase = base ? idxs.map((i) => base[i]) : null;
    for (let j = 0; j < m; j++) {
      const src = (j - s + m) % m;
      slots[idxs[j]] = old[src];
      if (base) base[idxs[j]] = oldBase[src];
    }
  },

  /* 装法照 rocogain / rocochart / rocomarkfollow：两侧各挂一份，不发 -sidestart、不上 chip 行。 */
  installBothSides(battle, source) {
    for (const side of battle.sides) {
      if (!side || side.sideConditions.rocodrive) continue;
      side.addSideCondition("rocodrive", source);
    }
  },

  onBeforeTurn(pokemon) {
    if (!pokemon || !pokemon.moveSlots) return;
    const shift = this.effect.driveTotal(pokemon);
    if (shift > 0) this.effect.rotate(pokemon, shift);
  },
}
