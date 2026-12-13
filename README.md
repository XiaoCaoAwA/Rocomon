# Rocomon 当前源码工程

本工程已接入本次聊天交付的放晴双模式版本。IDEA 项目目录为 `E:/Rocomon`。

## 构建

使用 JDK 21、现有 Gradle 8.12.1，在 IDEA 的 Gradle 面板运行 `:fabric:build`。
也可在工程根目录运行 `gradlew.bat :fabric:build --offline`（需要已有依赖缓存）。
产物：`fabric/build/libs/rocomon-fabric-0.4.262.jar`。
本次构建只启用 Fabric；保留旧 NeoForge 目录供历史参考，未进行该平台适配验证。

## 编译依赖

本机保留 `fabric/libs/cobblemon-fabric-1.8.2+1.21.1.jar`，仅供编译，不打入模组。
该本体 JAR 约133 MiB，按现有 .gitignore 不上传 Git；新检出工程需自行放入相同依赖。
SHA-256：`cae8ac328b61354fbe415208b8c6ffc12e7155094d0a87082e85e7914fb380c2`。

## 资料布局

所有源码资源以 `fabric/src/main/resources/` 为根目录。

- 物种注册：`data/cobblemon/species/`。
- 宝可梦模式：`data/cobblemon/species_modes/`、`moves/`、`abilities/`。
- 洛克模式：`data/rocomon/species_modes/`、`moves/`、`abilities/`。
- 印记/增益定义：`data/rocomon/mega_showdown/showdown/conditions/`。
- 图标：`assets/cobblemon/textures/battle/status/`。
- 翻译：`assets/cobblemon/lang/zh_cn.json`。

旧 `data/rocomon/profiles` 已移除。公共资源集中在 Fabric 模块，避免 common 的旧资源重复覆盖。

## 当前功能

- 保留双模式资料、文档中的宝可梦招式池、印记同步及同步包压缩修复。
- 迪莫使用原来的“最好的伙伴”，没有游弋、大地掌控。
- 迪莫宝可梦模式包含6个兼容光系招式。
- 放晴 `fangqing` 属于洛克技能；宝可梦目录中保留兼容脚本，使两个模式都可使用。
- 放晴普通增加5层、应对防御增加10层，每层光系威力+10%；本人永久增益，本场战斗换人保留，队友不继承，新战斗重置。
- 宝可梦模式放晴消耗PP，洛克模式耗能1。没有将其他旧增益统一改为永久。
- F8 移除两类自然刷新按钮，刷新由 `config/rocomon_systems.json` 控制。

## 本地脚本验证

安装本地 Python 和 Node.js 后，在项目根目录依次运行：

```text
python prepare-test-engine.py
node check-all-scripts.cjs
node test-fangqing.cjs
node test-dimo-light-moves.cjs
node test-modepack-engine.cjs
```

测试引擎从本机 Cobblemon JAR 提取到 `engine-verification/`，不提交 Git。
这些是脚本与战斗引擎验证，不代表已经启动Minecraft完成游玩实测。

## 替换备份

替换前源码、IDEA设置和未提交的中文翻译文件已保存到聊天 outputs 的 IDEA-before-replacement ZIP。
Git历史另有 bundle 备份。本次保留 `.git` 和 `.idea`。
为解决旧缓存文件访问权限，原 `.gradle` 与各模块 `build` 目录改名保留为 `*-before-codex-*`，不提交Git。
