# My Translation Exporter

Minecraft **1.21.1 / Java 21** 客户端工具，分别构建 **Fabric** 和 **NeoForge** 两个 jar。
通过指令导出 Nature's Compass 与 Explorer's Compass 中的条目名称。

## 安装与使用

1. 按加载器选择本模组的 jar。Fabric 还需要 Fabric API。
2. 安装对应的罗盘模组：导出生物群系需要 Nature's Compass，导出结构需要 Explorer's Compass。只装其中一个也可以使用对应功能。
3. 进入世界，打开一次对应的罗盘界面，等待条目加载，再关闭界面执行指令。切换服务器、世界或维度后需要重新打开。
4. 文件保存在**本机游戏目录的 `exported_trans/`**，聊天消息会给出绝对路径。

| 指令 | 输出 |
| --- | --- |
| `/exportBiomeTrans [json\|csv\|lang]` | 生物群系名称 |
| `/exportStructureTrans [json\|csv\|lang]` | 结构名称 |

省略格式时使用 `json`。这些是本地客户端指令，无需 OP 权限；服务器不需要安装本导出模组。
多人游戏仍需要服务器正常支持对应罗盘并向客户端同步条目。
本模组不支持服务器控制台导出；Fabric 不在独立服务器加载，NeoForge 的模组入口仅在客户端运行。

## 导出含义

- **JSON / CSV** 包含罗盘当前可选条目的 `id`、`translationKey`、`translatedName`、`displayName` 和 `hasTranslation`。
- `translatedName` 是当前语言与资源包解析出的原始文本；缺失时保留翻译键，`hasTranslation=false`。
- `displayName` 直接调用已安装罗盘的显示名称方法，跟随其补空格、是否翻译和缺失回退配置。
- **lang** 生成扁平 JSON，仅保留确实存在的原始翻译，适合语言文件；不把格式化回退名称写成已有翻译。需要完整的界面显示名称时使用 JSON / CSV。
- 数据来自罗盘同步的可选列表，跟随其黑名单、隐藏标签筛选；不是注册表全部条目，也不应用罗盘界面临时的文本搜索或排序。
- 不再导出旧版的单个 `structureSet`，它无法表示所有结构集合关系，也不是译名导出的必要信息。
- 所有格式按 ID 排序，使用 UTF-8。文件名包含格式及唯一后缀，多次导出不会覆盖。
- 游戏对象和名称仅在客户端线程读取；后台线程仅处理不可变快照和文件 I/O。一次只允许一个导出任务。

**2.0 的详细 JSON 使用 `schemaVersion: 2` 和统一的 `entries` 数组，替代旧版 `biomes` / `structures` 数组。**

## 构建

设置 `JAVA_HOME` 为 JDK 21，然后运行：

```powershell
.\gradlew.bat build
```

```sh
./gradlew build
```

产物分别位于 `fabric/build/libs/` 与 `neoforge/build/libs/`，选择不带 `sources` 的加载器 jar；
`common/build/libs/` 的 jar 仅用于开发，不能安装。

```powershell
.\gradlew.bat :common:test
.\gradlew.bat :fabric:runClient
.\gradlew.bat :neoforge:runClient
```

开发运行前将相应版本的罗盘和它所需的依赖放入对应运行目录的 `mods/`。
首次构建需要访问 Fabric、NeoForge、Mojang 和 Maven 仓库；项目不内置本机代理配置。

## 代码组织

- `common/`：不依赖游戏或加载器的快照、序列化、唯一文件写入及单元测试。
- `client/`：两个加载器共用的客户端命令、罗盘适配与后台导出协调。
- `fabric/`：Fabric Loom 构建、客户端入口与事件注册。
- `neoforge/`：NeoForge ModDevGradle 构建、客户端入口与事件注册。

两个加载器采用 Mojang 官方映射，并将 `common` 和 `client` 源码编译进各自产物，不额外依赖 Architectury API。
罗盘是可选集成，适配器通过明确的方法签名和字段名访问其 1.21.1 API。版本变化时会报告接口不兼容并记录异常，不静默编造结果。
已对照公开发行 jar 核实接口：两个罗盘的 Fabric `1.21.1-2.6.0-fabric`、NeoForge `1.21.1-3.4.0-neoforge`。

## 模板来源与参考

原项目中的 `fabric-loom`、`com.example`、初始化日志注释、`fabric.mod.json` 的官方示例地址和构建脚本结构，
与 [Fabric 官方示例模板](https://github.com/FabricMC/fabric-example-mod/tree/1.21) 一致。
这些证据支持“基于 Fabric 官方模板”，但无法区分网页生成器、IDE 向导或手动复制。
官方也提供 [模板生成器](https://fabricmc.net/develop/template/)。

此次多加载器结构参考 [MultiLoader-Template 的 1.21.1 分支](https://github.com/jaredlll08/MultiLoader-Template/tree/1.21.1)，
保留小工具所需的最少模块，未整套复制其模板或罗盘实现。

已核对的上游源码（2026-12-09）：

| 模组/加载器 | 分支与提交 | 显示名称方法 |
| --- | --- | --- |
| Nature's Compass / Fabric | [`fabric-1.21.1`, `0342b190`](https://github.com/MattCzyr/NaturesCompass/tree/0342b1900f6230b8ecba11253404fe584dcd2b3d) | `utils.BiomeUtils.getBiomeNameForDisplay` |
| Nature's Compass / NeoForge | [`neoforge-1.21.1`, `3a5d8534`](https://github.com/MattCzyr/NaturesCompass/tree/3a5d8534cc52f492c78f8d525f83bbe9a89e642f) | `util.BiomeUtils.getBiomeNameForDisplay` |
| Explorer's Compass / Fabric | [`fabric-1.21.1`, `8ea15e02`](https://github.com/MattCzyr/ExplorersCompass/tree/8ea15e0229fe67b472c517027f58abd1ae8214cb) | `util.StructureUtils.getStructureName` |
| Explorer's Compass / NeoForge | [`neoforge-1.21.1`, `53fb4478`](https://github.com/MattCzyr/ExplorersCompass/tree/53fb4478fc44197d4d159c9e83928368ed1e0f45) | `util.StructureUtils.getPrettyStructureName` |

## 游戏内回归检查

2.0.0 已完成的构建、单元测试及真实客户端验证见 [TESTING.md](TESTING.md)。

每个加载器分别检查：缺少罗盘时给出安装提示；未打开罗盘时给出同步提示；打开后导出三种格式；
对比罗盘中的原版、模组和缺失翻译条目；切换语言、资源包、罗盘名称配置后重新导出；
切换世界/维度后拒绝使用旧列表；多人服务器无 OP 时仍导出到本机；连续导出不覆盖；只安装一种罗盘时不影响另一条命令的错误提示。
