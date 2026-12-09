# 2.0.0 验证记录

日期：2026-12-09。Minecraft 1.21.1，Windows 11，JDK 21。

## 构建与核心测试

- Fabric Loader 0.16.9 / Fabric API 0.109.0+1.21.1。
- NeoForge 21.1.80。
- 两个加载器构建成功，发行 jar 的入口、共享类、元数据版本、图标与许可证均已核实。
- Fabric 发行 jar 中用于反射的 Minecraft 类参数已重映射为 intermediary，与公开罗盘 jar 的方法签名一致。
- 6 项 JUnit 测试通过：JSON 缺失翻译与显示名区分、语言文件仅包含真实原文、连续混合导出不覆盖、UTF-8 与目录创建、CSV 特殊字符、不可变排序快照。

## 真实客户端回归

使用独立开发运行目录和测试存档，通过游戏界面操作；加载的是两个罗盘的公开发行 jar。
未修改日常游戏实例或存档。开发实例运行本项目源码，并非独立启动安装后的发行 jar。

| 环境 | 实际操作与结果 |
| --- | --- |
| NeoForge，两个罗盘 1.21.1-3.4.0-neoforge，en_us | 启动、创建世界、打开两种罗盘成功；未打开罗盘执行导出时正确提示先同步；生物群系 JSON 导出 64 条，结构 JSON 导出 34 条。 |
| NeoForge，结构 CSV / lang | CSV 34 条，与 JSON 条目数一致；lang 31 条，与 JSON 中 `hasTranslation=true` 的条目逐项一致，缺失项未被写入。 |
| NeoForge，显示名称抽查 | 罗盘界面中的 Ancient City、Bastion Remnant、Buried Treasure、Desert Pyramid 与导出相符；Ancient City 的缺失翻译保留原始键，显示名使用罗盘回退。 |
| Fabric，两个罗盘 1.21.1-2.6.0-fabric，zh_cn | 启动、进入测试世界、打开两种罗盘成功；生物群系 JSON 64 条，结构 JSON 34 条。 |
| Fabric，自定义中文资源包 | 将恶地译名覆盖为“测试ForestHills”，罗盘搜索结果和 JSON `displayName` 均为“测试Forest Hills”，`translatedName` 保留原文。将古城译名覆盖为“测试古城”，结构 JSON 正确使用该译名并标记已有翻译。 |
| Fabric，生物群系 CSV / lang | 均导出 64 条；CSV 保留中文原文与补空格显示名的差别；lang 保留“测试ForestHills”，未写入界面加工后的值。 |

真实导出数据也分别经过 JSON 解析、CSV 解析、条目数量和字段断言检查。
临时测试资源包、下载的上游 jar、游戏存档、日志与导出文件均不纳入版本控制。

## 验证边界

本次验证涵盖上述版本的本地集成服务器和开发客户端。
未进行独立多人服务器连接、其他第三方整合包、独立安装发行 jar、全部罗盘配置组合及切换维度后的完整回归。
这些场景不属于本次已通过结果的声明范围。
