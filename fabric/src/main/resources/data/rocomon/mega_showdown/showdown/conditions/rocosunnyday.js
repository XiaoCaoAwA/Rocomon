{
  name: "RocoSunnyDay",
  /* 洛克晴天（甲方 2026-09-30「环境效果持续八个回合，把晴天做个适配：天气为晴天时，双方的火系
     技能威力+75%」）。百科里没有「晴天」这一档天气，也没有把它挂上来的招。
     ⚠⚠ 这一条**已经从同名覆盖改成独立身份**（甲方 2026-10-08 那份《隔离与能耗架构改造方案》#1）：
     旧写法是同名盖掉 MSD 自带的那条 sunnyday（那张表按 id 覆盖基表），后果是
     ① 关着洛克玩法时那场晴天也不是原生那一场（时长 8、没有干燥皮肤/太阳之力豁免、没有削水），
     ② 官方以后改 sunnyday 就一直撞同名覆盖。现在原生 sunnyday 一个字不碰，
     洛克玩法开着时由 rocoweather.onSetWeather 把有人要挂晴天这一件事换成挂这一条。

     只带「火系 ×1.75」这一条。原生晴天自带的 onImmunity（干燥皮肤/太阳之力那一类豁免）和
     削水系那半条都不抄 —— 甲方点的是洛克的规则，不是把宝可梦的晴天翻译一遍。
     接缝和 rocorain 同一条：battle-actions.js:2213 的 runEvent("WeatherModifyDamage", …)。 */
  effectType: "Weather",
  duration: 8,
  rocoWeather: "rocosunnyday",
  /* 天光按这一条决定自己变成什么系别（甲方 2026-09-30：晴天火系）。 */
  rocoType: "rocofire",

  onWeatherModifyDamage(damage, attacker, defender, move) {
    if (defender.effectiveWeather() !== "rocosunnyday") return;
    /* 不再问总闸：**身份即归属**（方案 §8.2）。闸=关时它根本不在场上，这件事由两处保证 ——
       ① 唯一入口 rocoweather.onSetWeather 的换挂那一支排在闸=开那一支之后；
       ② 它自己的 id 已经列进 rocoweather.rocoWeather（那一条是「闸=关时洛克天气也不许挂」），
       所以连作者自写一条 weather: "rocosunnyday" 的招都挂不上来。
       ⇒ 这一颗处理器里不许出现第二份判定（铁律 #38：一个 id 只许有一种口径）。 */
    if (move.type === "rocofire") {
      this.debug("适配晴天：火系威力+75%");
      return this.chainModify(1.75);
    }
  },

  onFieldStart(field, source, effect) {
    this.add("-weather", "RocoSunnyDay");
  },

  onFieldResidualOrder: 1,
  onFieldResidual() {
    /* ⚠ 这一条**必须**也发洛克那条的名字。客户端 FieldSync.observe 是按机器行里的**显示名**
       过 Ids.toId() 认「现在场上是什么天气」的（FieldSync.java:19-24 那三条形状是探针量出来的）
       ⇒ 这里写成 "SunnyDay" 会让每一回合那条 upkeep 把角标认回**原生**那颗 = 屏上天气悄悄换身份。 */
    this.add("-weather", "RocoSunnyDay", "[upkeep]");
  },

  onFieldEnd() {
    this.add("-weather", "none");
  },
}
