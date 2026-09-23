# Rocomon

Minecraft 1.21.1 Cobblemon 附属模组（Fabric / NeoForge，Architectury）。

## 内容

- **化茧 · 化蝶专用特性与战斗形态扩展 1.1.0**（原数据包，已内置于模组）
  - 数据：`common/src/main/resources/data/jostar/`
  - 语言：`common/src/main/resources/assets/cobblemon/lang/`
  - 设计与规则说明：[docs/化茧-设计说明.md](docs/化茧-设计说明.md)

模组 JAR 会自动加载上述 data/assets，无需再单独启用数据包或资源包。**不要同时加载原 ZIP 数据包**，否则会重复注册。

## 依赖

- Cobblemon ≥ 1.8.1
- Mega Showdown ≥ 1.2.0
- Architectury API ≥ 13.0.8

## 构建

```
./gradlew build "-Dorg.gradle.java.home=C:\Program Files\Java\jdk-21"
```

产物位于 `fabric/build/libs/` 与 `neoforge/build/libs/`。
