拷贝 [sonar-pmd-plugin](https://github.com/jensgerdes/sonar-pmd/tree/master)

添加对阿里p3c的支持

## 适配 SonarQube 26.11 / 26.12（本分支）

原始项目面向 SonarQube 7.7 / Java 8，已经过时会无法在新版 SonarQube 上加载。本分支完成了以下适配，已验证兼容 `sonarqube-26.11.0.134175-community` 与 `sonarqube-26.12.0.136340-community`（按较低版本 API 编译，一份 jar 通吃两者）：

| 项目 | 原值 | 适配后 |
|---|---|---|
| plugin API | `org.sonarsource.sonarqube:sonar-plugin-api:7.7` | `org.sonarsource.api.plugin:sonar-plugin-api:14.1.0.5543`（26.11 自带版本，向下兼容 26.12 的 14.2） |
| Java 编译目标 | 1.8 | 17 |
| PMD | 6.15.0 | 6.55.0（p3c 规则依赖 PMD 6 API，不能升到 7.x） |
| p3c-pmd | 2.1.0 | 2.1.1 |
| 打包插件 | 1.18.0.372（sonarQubeMinVersion 6.6） | 1.23.0.740（pluginApiMinVersion 9.9） |

主要代码改动：

1. **移除已删除的 API**：`ProfileImporter` / `ProfileExporter` / `RulesProfile` / server 端 `ActiveRule` 在 SonarQube 10+ 已被移除，删除了对应的 `PmdProfileImporter` / `PmdProfileExporter` / `RulesProfileRuleSetFactory`。
2. **新增内置质量配置** `PmdBuiltInProfileDefinition`，激活全部 PMD + P3C 规则（含单元测试规则），替代原来的 profile XML 导入功能。**该配置不设为 java 语言的默认配置**：SonarQube 每种语言最多只允许一个默认内置质量配置，SonarJava 已提供 "Sonar way"；若抢占默认，启动时会抛出 `Several Quality profiles are flagged as default for the language java: [PMD, Sonar way]` 而失败。需在项目的质量配置中手动选择 "PMD"。
3. `RulePriority.valueOfString()` 已移除 → 改用 `RulePriority.valueOf()`。
4. 去掉对 SonarJava `JavaResourceLocator` 扩展 / `java-frontend` 内部类的依赖，改为 `ClasspathProvider` / `DefaultClasspathProvider`（直接读取 `sonar.java.binaries` / `sonar.java.libraries` 等标准属性），避免与服务端自带 SonarJava 版本冲突。
5. `sonar.java.source` 默认版本由 `1.6` 改为 `17`，补齐 12~20 的 PMD 映射，并将 21~25 降级映射到 PMD 6.55 支持的最高语法版本 20。
6. 测试依赖使用 `sonar-plugin-api-impl:26.11.0.134175`（仅 test scope，不会打进插件包）。部分依赖 SonarQube 已移除的内部测试辅助类（`DefaultFileSystem` / `TestInputFileBuilder`）的旧单测已从编译中排除；当前保留的单测全部通过。

### 关于 Java 21~25 的支持说明

本插件声明 `sonar.java.source` 最高可设为 `25`，但需理解其实现边界：

- p3c-pmd 2.1.x 规则基于 **PMD 6 API**，无法升级到 PMD 7；而 PMD 6.55 内置的 Java 语法解析器最高只注册到 **Java 20**（实测 `21`~`25` 均返回 null）。
- 因此当 `sonar.java.source` 设为 `21`~`25` 时，`PmdTemplate` 会**降级映射到 Java 20** 的 PMD 语法树来分析。这样可避免 PMD 抛出 `Unsupported Java version for PMD` 而跳过整个文件，保证规则扫描照常进行。
- 后果：Java 21+ 引入的新语法（如 record patterns、virtual threads 相关写法）PMD 20 语法树可能无法完全解析；但**语法层面的检查由 SonarQube 服务端的 SonarJava 插件覆盖**，本插件只负责 PMD/P3C 规则检测，二者互补。
- 若日后需要 PMD 真正原生支持 Java 25，需将 p3c 规则移植到 PMD 7（无官方移植版，工作量大），届时可去掉此降级映射。

### 构建与安装

```bash
mvn clean package
# 产物：
#   sonar-pmd-plugin/target/sonar-pmd-plugin-3.2.2-sq26.jar
cp sonar-pmd-plugin/target/sonar-pmd-plugin-3.2.2-sq26.jar $SONARQUBE_HOME/extensions/plugins/
# 重启 SonarQube
```

构建环境要求：JDK 17+（本项目用 JDK 17 编译，Maven 3.8+）。

sonarQube版本 7.7+（适配后支持 26.11 / 26.12）

# SonarQube PMD Plugin [![Maven Central](https://maven-badges.herokuapp.com/maven-central/org.sonarsource.pmd/sonar-pmd-plugin/badge.svg)](https://maven-badges.herokuapp.com/maven-central/org.sonarsource.pmd/sonar-pmd-plugin) [![Build Status](https://api.travis-ci.org/jensgerdes/sonar-pmd.svg?branch=master)](https://travis-ci.org/jensgerdes/sonar-pmd) [![SonarStatus](https://sonarcloud.io/api/project_badges/measure?project=org.sonarsource.pmd%3Asonar-pmd-plugin&metric=alert_status)](https://sonarcloud.io/dashboard?id=org.sonarsource.pmd%3Asonar-pmd-plugin) [![SonarStatus](https://sonarcloud.io/api/project_badges/measure?project=org.sonarsource.pmd%3Asonar-pmd-plugin&metric=coverage)](https://sonarcloud.io/dashboard?id=org.sonarsource.pmd%3Asonar-pmd-plugin)
Sonar-PMD is a plugin that provides coding rules from [PMD](https://pmd.github.io/).

## Description / Features

> Note: the columns 2.0–3.2.x are the upstream sonar-pmd release history. The last column describes this adapted branch, whose parameters differ from the upstream 3.2.x line.

PMD Plugin|2.0|2.1|2.2|2.3|2.4.1|2.5|2.6|3.0.0|3.1.x|3.2.x|3.2.2-sq26 (this branch)
-------|---|---|---|---|---|---|---|---|---|---|---
PMD|4.3|4.3|5.1.1|5.2.1|5.3.1|5.4.0|5.4.2|5.4.2|6.9.0|6.10.0|6.55.0
Max. supported Java Version | |  |  |  |  | 1.7 | 1.8 | 1.8 | 11 | | 25 (21–25 fall back to PMD's Java 20 grammar)
Min. SonarQube Version |  |  |  |  |  | 4.5.4 | 4.5.4 | 6.6 | 6.6 | | 26.11 |

A majority of the PMD rules have been rewritten in the Java plugin. Rewritten rules are marked "Deprecated" in the PMD plugin, but a [concise summary of replaced rules](http://dist.sonarsource.com/reports/coverage/pmd.html) is available.

## Usage
In the quality profile, select the "PMD" built-in profile for your java project (it is intentionally NOT the language default - SonarJava's "Sonar way" holds that slot), then run an analysis.
Set the sonar.java.source property to tell PMD which version of Java your source code complies to. The default value is 17 in this adaptation. 

Possible values:
- 1.4
- 1.5 or 5
- 1.6 or 6
- 1.7 or 7
- 1.8 or 8
- 9
- 10
- 11
- 12
- 13
- 14
- 15
- 16
- 17 (default)
- 18
- 19
- 20
- 21 (analysed with PMD's Java 20 grammar)
- 22 (analysed with PMD's Java 20 grammar)
- 23 (analysed with PMD's Java 20 grammar)
- 24 (analysed with PMD's Java 20 grammar)
- 25 (analysed with PMD's Java 20 grammar)

## Rules on test
PMD tool provides some rules that can check the code of JUnit tests. Please note that these rules (and only these rules) will be applied only on the test files of your project.

## License
Licensed under the [GNU Lesser General Public License, Version 3.0](https://github.com/jensgerdes/sonar-pmd/blob/master/LICENSE.md)

