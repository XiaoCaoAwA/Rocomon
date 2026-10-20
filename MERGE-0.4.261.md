# 0.4.261 合并说明

本次将本地已修复的 Fabric 0.4.261 合入现有 Architectury 项目。保留原项目作者和入口，并保留 common 中化茧的全部代码与资源。

## 模块

- common：原合作项目内容保持不变。
- fabric：新增 com.globalbattle 下 187 个 Java 文件，以及洛克精灵、技能、特性、印记、图标和设置界面资源。
- neoforge：保持原项目状态，本次未移植新增战斗系统。

原交接源码有缺失实现，因此新增基础代码从实际 0.4.261 JAR 恢复，并适配本项目的 Mojang 映射及 Java 21。保留本地模组的团队署名；原项目许可文件不变。

## 保留的修复

- 已制作的特性、状态栏图标及蓄力能量与替代蓄力技能修复。
- 玩家独立的洛克系统开关、首次战斗模式选择、记忆选择和刷新开关。
- PvP 洛克条款、队伍资格和携带物限制，胜负仍按队伍全部倒下。
- 普通宝可梦与洛克能量、印记等系统隔离。
- 设置类位于 com.globalbattle.settings，Mixin 位于 com.globalbattle.inject.settings，避免原先的 IllegalClassLoadError。

## 构建

使用 Java 21，在项目根目录执行：

```powershell
.\gradlew.bat -Penabled_platforms=fabric :fabric:build
```

成品位于 fabric/build/libs，使用不含 dev、sources 字样的 JAR。替换旧版 rocomon，避免同时安装两个相同 ID 的模组。

新增编译依赖为 Mega Showdown 1.2.0（Modrinth 版本 TKdAixuR）、Mod Menu 11.0.3 和 Kotlin 标准库。依赖通过 Maven 下载，未将第三方 JAR 提交进源码。

运行环境：Minecraft 1.21.1、Java 21、Fabric Loader 0.19.0 以上、Fabric API 0.116.10 以上、Cobblemon 1.8.1（低于 1.9）、Mega Showdown 1.2.0 以上以及原项目 Architectury 前置。

本次未提交或推送远程仓库。合并源码与打包检查不等于已完成真实游戏及联机回归验证。

## 本次验证结果

187 个新增 Java 源文件通过 Java 21 编译；Gradle :fabric:build 成功；成品核对通过原项目 common 全部文件、682 项本地资源、语言合并、Mixin 配置和 refmap、Java 字节码版本。尚未启动真实游戏测试。构建过程中部分旧版 Mixin 的跨映射选择器产生重映射警告，已保留 0.4.261 的原始 refmap；实际游戏内挂钩效果仍需回归验证。
