# BigData SQL Helper — IntelliJ IDEA 插件

一个强大的 IntelliJ IDEA 插件，为大数据开发者提供专业的 SQL 开发支持，支持 **Hive SQL**、**Spark SQL** 和 **Flink SQL**。

## 功能特性

### 🎯 P0 核心功能

#### 1. **实时语法校验** ✅
- 后台异步解析 SQL，检测语法错误
- 红色波浪线标记错误位置
- 支持 SLL → LL 自适应解析策略提升性能

#### 2. **关键字高亮** ✅
- 彩色语法高亮
- 支持注释、字符串、数字、关键字等多种元素
- 每个方言独立的关键字集合

#### 3. **智能代码补全** ✅
四级优先级补全:
1. **关键字** (Priority 100) — SELECT, FROM, JOIN 等
2. **SQL 函数** (Priority 90) — COUNT, SUM, AVG 等，支持 Hover 文档
3. **表名** (Priority 80) — 从元数据 JSON 加载
4. **列名** (Priority 70) — 带类型和注释提示

#### 4. **代码格式化** ✅
- **Ctrl+Alt+L** — 格式化 SQL 代码
- 使用 `sql-formatter` 库
- 支持关键字大小写、缩进等配置

#### 5. **查找和重命名** ✅
- **Ctrl+F7** — 查找 CTE 名称和表别名的用法
- **Shift+F6** — 文件范围内的重命名
- 支持弹窗输入和 Undo

### 🚀 P1 增强功能

#### 6. **函数悬停文档** ✅
- **Ctrl+Q** — 查看 SQL 函数详细文档
- 包含：签名、参数说明、返回类型、使用示例
- 30+ 内置函数（可从 JSON 扩展）

#### 7. **语义检查** ✅
- 缺失 GROUP BY 列警告
- 隐含笛卡尔积检测
- SELECT * 性能警告
- 未定义列检查（需加载元数据）

#### 8. **SQL 结构导航** ✅
- 左侧 **Outline 面板** 显示 SQL 结构
- 显示 CTE、SELECT、表、JOIN 等元素
- 点击导航到对应位置

#### 9. **代码折叠** ✅
- CTE 块折叠：`WITH cte AS (...)`
- 子查询折叠：`FROM (...)`
- 块注释折叠：`/* ... */`

#### 10. **执行计划可视化** ✨ **核心差异化功能**
- **右键 → Show Execution Plan** 或 **Ctrl+Shift+E**
- DAG 图形化展示执行计划树
- 支持 Spark 和 Flink EXPLAIN 输出
- 节点按类型彩色标记：
  - 🟢 Green：Scan 操作
  - 🔵 Blue：Join 操作
  - 🟠 Orange：Aggregate 操作
  - 🔴 Red：Exchange (Shuffle) 操作

#### 11. **优化建议** ✨
自动检测并建议优化：
- 🔴 笛卡尔积警告
- 🟠 全表扫描检测
- 🟡 过度 Shuffle 警告
- 💡 Broadcast Hint 建议

#### 12. **本地元数据支持** ✅
- 从 `bigdata-schema.json` 加载表/列元数据
- 支持自定义元数据路径
- 自动监听文件变化并重载

## 安装与配置

### 系统要求
- **IntelliJ IDEA** 2024.1.7 - 2025.1.*（Community 或 Ultimate）
- **Java** 17+
- **Gradle** 8.10+

### 构建插件

```bash
cd bigdata-sql-helper

# 编译并构建插件
./gradlew buildPlugin

# 输出: build/distributions/bigdata-sql-helper-1.0.0-SNAPSHOT.zip
```

### 安装插件

1. 打开 IntelliJ IDEA
2. **Settings → Plugins → Install plugin from disk**
3. 选择 `build/distributions/bigdata-sql-helper-1.0.0-SNAPSHOT.zip`
4. 重启 IDE

或者从源代码直接运行测试实例：
```bash
./gradlew runIde
```

### 配置元数据

1. **Settings → Tools → BigData SQL Helper**
2. 配置 Schema 文件路径（可选）：
   - 自动查找顺序：
     1. 自定义路径（如配置）
     2. `{project_root}/bigdata-schema.json`
     3. `{project_root}/.idea/bigdata-schema.json`
     4. `{project_root}/src/main/resources/bigdata-schema.json`

示例 `bigdata-schema.json`：
```json
{
  "databases": [
    {
      "name": "ods",
      "tables": [
        {
          "name": "ods_order_info",
          "comment": "订单信息表",
          "columns": [
            {
              "name": "order_id",
              "type": "BIGINT",
              "comment": "订单 ID",
              "nullable": false
            },
            {
              "name": "user_id",
              "type": "BIGINT",
              "comment": "用户 ID",
              "nullable": false
            }
          ],
          "partitionColumns": ["dt"]
        }
      ]
    }
  ]
}
```

## 支持的 SQL 方言

### Hive SQL
- **文件扩展名**: `.hql`, `.hive`
- **特有语法**: LATERAL VIEW, EXPLODE, DISTRIBUTE BY, CLUSTER BY
- **关键字**: 120+ Hive 特定关键字

### Spark SQL
- **文件扩展名**: `.ssql`, `.spark.sql`
- **特有语法**: PIVOT, UNPIVOT, 高阶函数 (TRANSFORM, FILTER, AGGREGATE)
- **关键字**: 130+ Spark 特定关键字

### Flink SQL
- **文件扩展名**: `.fsql`, `.flink.sql`
- **特有语法**: WATERMARK, 时间窗口 (TUMBLE, HOP, CUMULATE), MATCH_RECOGNIZE
- **关键字**: 130+ Flink 特定关键字

## 快捷键

| 快捷键 | 功能 |
|--------|------|
| **Ctrl+Space** | 代码补全 |
| **Ctrl+Q** | 显示文档 |
| **Ctrl+Alt+L** | 格式化代码 |
| **Ctrl+F7** | 查找用法 |
| **Shift+F6** | 重命名 |
| **Ctrl+Shift+E** | 显示执行计划 |
| **Ctrl+Enter** | 在执行计划面板分析 |

## 项目结构

```
bigdata-sql-helper/
├── src/
│   ├── main/kotlin/com/github/bigdatasql/
│   │   ├── core/               # 核心语言类
│   │   ├── dialect/            # Hive, Spark, Flink 方言
│   │   ├── psi/                # PSI 文件和 Token 类型
│   │   ├── highlight/          # 语法高亮
│   │   ├── completion/         # 代码补全
│   │   ├── annotator/          # 错误注解
│   │   ├── inspection/         # 代码检查
│   │   ├── formatter/          # 代码格式化
│   │   ├── reference/          # 查找/重命名
│   │   ├── documentation/      # 函数文档
│   │   ├── structure/          # 结构视图
│   │   ├── folding/            # 代码折叠
│   │   ├── metadata/           # 元数据服务
│   │   ├── settings/           # 设置面板
│   │   ├── actions/            # 编辑器操作
│   │   └── visualize/          # 执行计划可视化
│   ├── main/antlr/             # ANTLR4 语法文件 (.g4)
│   └── main/resources/         # 图标、国际化等
├── build.gradle.kts            # Gradle 构建配置
├── bigdata-schema.json         # 示例元数据
└── README.md                   # 本文件
```

## 开发环境设置

### 前置条件
- JDK 17+
- IntelliJ IDEA IDE（用于开发）

### 克隆和构建
```bash
git clone https://github.com/bigdatasql/bigdata-sql-helper.git
cd bigdata-sql-helper

# 构建插件
./gradlew buildPlugin

# 或在 IDE 中运行测试实例
./gradlew runIde
```

## 文件类型关联

| 扩展名 | 方言 | 图标 |
|--------|------|------|
| `.hql`, `.hive` | Hive SQL | 🟧 |
| `.ssql`, `.spark.sql` | Spark SQL | 🟥 |
| `.fsql`, `.flink.sql` | Flink SQL | 🔴 |

## 已知限制

1. **查找/重命名**: 仅支持文件范围，不支持跨文件
2. **元数据**: 需要手动配置 `bigdata-schema.json`，不支持直连数据库查询
3. **执行计划**: 支持 Spark 和 Flink EXPLAIN 输出格式，Hive 支持有限
4. **性能**: 大文件 (>10MB) 可能响应较慢

## 常见问题

### Q: 如何禁用某个检查？
**A**: Settings → Inspections → BigData SQL，找到相应检查并取消勾选。

### Q: 代码补全不显示表名怎么办？
**A**: 
1. 确认 `bigdata-schema.json` 已加载（Settings → Tools → BigData SQL Helper）
2. 点击 "Reload Now" 按钮重新加载
3. 检查 JSON 格式是否正确

### Q: 执行计划分析失败怎么办？
**A**: 
1. 确认选择了正确的 SQL 方言（Hive/Spark/Flink）
2. 确认粘贴的 EXPLAIN 输出格式正确（完整的树形结构）
3. 查看 IDE 事件日志了解详细错误

### Q: 如何更新内置函数列表？
**A**: 编辑对应的 JSON 文件：
- `src/main/resources/documentation/hive-functions.json`
- `src/main/resources/documentation/spark-functions.json`
- `src/main/resources/documentation/flink-functions.json`

重新构建插件后生效。

## 贡献指南

欢迎提交 Issue 和 Pull Request！

### 报告 Bug
请在 GitHub 上提交 Issue，包含：
- IDE 版本和插件版本
- 重现步骤
- 错误日志（Help → Show Log in Finder）

### 提交功能建议
提交 Feature Request 时，请说明：
- 功能描述
- 使用场景
- 预期行为

## 许可证

MIT License — 详见 LICENSE 文件

## 致谢

- ANTLR4 - 语法解析框架
- IntelliJ Platform SDK - IDE 集成框架
- sql-formatter - SQL 格式化库
- 所有贡献者和使用者的反馈

---

**版本**: 1.0.0-SNAPSHOT  
**最后更新**: 2024  
**维护者**: BigData SQL Helper Community
