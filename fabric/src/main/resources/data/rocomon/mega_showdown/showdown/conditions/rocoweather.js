{
  name: "Roco Weather",
  /* 洛克只有四条天气（词条 3006/3007/3008/3021），Cobblemon/MSD 自带的那几条一律不许生效
     —— ⚠ 从 0.4.177 起晴天**也在拦的名单里**（甲方《洛克玩法隔离与能耗架构改造方案》#1）：
     旧写法是「唯一的例外是晴天」+ 我们自己放一份同名覆盖的 sunnyday.js，后果是关着洛克玩法时
     那场晴天也不是原生那一场（8 回合、没有干燥皮肤/太阳之力豁免、没有削水）。
     现在原生那条一个字不碰，闸=开时由下面 onSetWeather 把晴天换成洛克自己的 rocosunnyday。
     钉的是引擎自己那把闸，不是去删内置条件的数据：sim/field.js 的 setWeather 里写着
        if (source) { const result = this.battle.runEvent("SetWeather", source, source, status);
                      if (!result) return null; }
     而招式发动天气走的正是 battle-actions.js:1606 的
        field.setWeather(moveData.weather, source, move)   ← source 传了，闸就跑得到
     所以这里按 id 否掉原生那七条，洛克四条原样放行。特性发动天气（降雨/干旱…）同一条路，
     一并拦住，不用逐个特性去摘。

     和 rocoenergy / rococritzero 同一套「系统底座」口径：不发 -sidestart 文字、不进印记名册、
     不参与极性互斥，玩家看不见它，只有战斗结果不一样。 */
  effectType: "SideCondition",

  /* MSD 内置 conditions.js 里 effectType 为 Weather 的那几条（含三条极端天气）。
     sunnyday 不在列 —— 甲方 2026-09-30 点名把晴天**适配**成洛克规则而不是禁掉，所以那条天气照常
     挂得上，只是挂上来的是同名覆盖过的 sunnyday.js（8 回合、只加火系）。 */
  banned: ["raindance", "sandstorm", "hail", "primordialsea", "desolateland", "deltastream", "sunnyday"],

  installBothSides(battle, source) {
    /* addSideCondition 必须要 source（引擎抛 "setting sidecond without a source"），
       所以和 rocoenergy 一样把触发它的那只精灵传进去。 */
    for (const side of battle.sides) {
      if (side && !side.sideConditions.rocoweather) side.addSideCondition("rocoweather", source);
    }
  },

  /* 洛克只有那四条（词条 3006/3007/3008/3021）+ 洛克晴天（0.4.177 那条独立身份）。甲方 2026-10-05
     「关闭洛克战斗系统后有没有把冻结改回cobblmon的」补的就是这一格：闸=关时它们**也不许挂上来** ——
     不然场上挂着的还是洛克暴风雪，而它每一回合往双方槽上推的冻结印记现在被 GK 组那条闸拦在外面
     ⇒ 天气在、效果没有，读起来像坏了。
     rocosunnyday 加在这一格是同一条道理的延伸（方案 §1 那句「洛克条件只由洛克玩法调用」+
     验收 5「关掉洛克后没有残留洛克晴天」）：它唯一的挂法本来是下面闸=开那一支的换挂，
     但作者要是自己写一条 weather: "rocosunnyday" 的招，关着玩法时也得挡住。 */
  rocoWeather: ["rocorain", "rocosandstorm", "rocosnowstorm", "rocostorm", "rocosunnyday"],

  onSetWeather(target, source, weather) {
    /* 禁令跟着总闸走（甲方 2026-10-05「设定洛克系统默认关闭」）：闸=关时原生天气必须挂得上，
       否则"默认关闭"的原生侧连天气都没有，天光那张原生天气→原生系别的表也永远读不到。
       闸的判定问 rocoenergy.rocoOn() 那唯一一处（0.4.120 那座桥），不写第二份。 */
    const b = this.battle || this;
    const en = b.dex.conditions.get("rocoenergy");
    if (en && en.exists && typeof en.rocoOn === "function" && en.rocoOn() === false) {
      /* 关着 ⇒ 只挡洛克那四条，原生的一律放行（这一支必须排在 banned 那道闸**之前**：
         反过来写的话关着时洛克天气也走进 banned 判断，而 banned 里没有它们 ⇒ 白放）。 */
      if (this.effect.rocoWeather.indexOf(weather.id) >= 0) return false;
      return;
    }
    if (this.effect.banned.indexOf(weather.id) >= 0) {
      /* ⚠ 晴天这一格**不是**只否掉：闸=开时把「有人要挂晴天」这件事换成挂洛克那条独立身份。
         两条写法都是从引擎现读回来的，不是照旧备忘抄的：
         · 必须走 b.field.setWeather —— sim/field.js:66 的 runEvent("SetWeather", source, source, status)
           配合 sim/battle.js:728-740（把 target 从 Pokemon 折到 side）⇒ handler 收到的 target 是**那只精灵**，
           Field 根本没传进这个事件，写 target.setWeather(...) 会 TypeError、整场战斗断在第一条天气。
         · 换挂完必须 return **null** 不是 false —— battle-actions.js:2017-2021 自陈
           undefined=成功 / null=静默失败 / false=大声失败，而 sim/field.js:68-73 收到 false 且
           sourceEffect.weather 有值（大晴天正是 data/moves.js:19508 那条）时发一条 |-fail|
           ⇒ 屏上会打出「大晴天 失败了」，而场上明明挂着洛克晴天 = 一条假线索。
         递归安全：内层那趟的事件里 weather.id = rocosunnyday，既不等于 sunnyday（不再换挂）、
         也不在 banned 里（不被否掉），直接放行。 */
      if (weather.id === "sunnyday") {
        b.field.setWeather("rocosunnyday", source, this.effect);
        return null;
      }
      return false;
    }
  },
}
