# 0.4.262 修复

修复 0.4.261 合并版进入战斗技能界面时 Float cannot be cast to Integer 崩溃。

原因是 MoveTileEnergyCostMixin 绘制能耗图标与记录坐标时，错误地将 float 装箱为 Object 后转为 int，运行时尝试将 Float 强转 Integer。6 处转换均改为直接的 float 到 int 数值转换。

验证：Gradle Fabric build 成功；成品字节码核对旧版 6 处错误强转均替换为 f2i；JAR 仅修改该类与版本元数据，兼容 Java 21。未完成真实游戏运行验证。

将 rocomon-fabric-0.4.262.jar 替换 mods 内旧版 Rocomon，避免同时安装多个版本。
