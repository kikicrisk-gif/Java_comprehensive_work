# 个人多账本收支管理系统

Java 课程综合设计项目。每本账独立编号，按录入顺序生成收支流水和余额快照。

**答辩前优先阅读 [本轮分工、JUnit 与验收清单](docs/defense.md)**。本轮为单用户多账本，数据库选用 MySQL 8.4。若旧材料与本轮清单冲突，以本轮清单为准。

**王华鑫第一次接手**　先读下方「开始协作」，再打开 [CSV 任务清单与 Codex 指导书](docs/csv-handoff.md)。[小组分工与联调表](docs/team.md) 记录双方职责和单独答辩的准备要求。

## 开始协作

1. 使用受邀 GitHub 账号接受私有仓库的协作者邀请。已克隆过仓库的同学跳过克隆，先用 `git status` 检查本地改动。
2. 从 `develop` 创建功能分支。只在第一次创建分支时执行最后一条命令。之后继续使用已创建的分支。

```powershell
git clone https://github.com/kikicrisk-gif/Java_comprehensive_work.git
Set-Location Java_comprehensive_work
git switch develop
git pull --ff-only origin develop
git switch -c feature/csv-export
```

3. 用 VS Code 或 Codex 打开仓库根目录，按下节编译并运行一次。直接使用仓库内的 `Entry` 和 `EntryType`，不要从旧任务包复制同名文件。
4. 将以下内容交给自己的 Codex，先完成第一步并当场解释结果。

> 我是王华鑫。请先阅读 docs/defense.md、README.md、docs/team.md、docs/csv-handoff.md，检查当前分支、JDK 和实际源码。按第一个未完成步骤指导我，每次只讲一个任务。先说明用途、语法和数据流，让我亲手写，再检查我的实现、实际运行、给出提示并追问一道个人答辩题。等我回答后再进入下一步。不要代写实现、修改队友源码或自动推送。第一步先用一笔早餐支出解释原始金额与带符号金额。

## 编译与启动

首次交接使用 OpenJDK 27、UTF-8 和默认包。在项目根目录运行以下 PowerShell 命令。当前版本只需 JDK，无需数据库或构建工具。

```powershell
java -version
javac -version
New-Item -ItemType Directory -Path .\out -Force | Out-Null
$sources = (Get-ChildItem -LiteralPath .\src -Filter '*.java').FullName
javac -encoding UTF-8 -d .\out $sources
if ($LASTEXITCODE -eq 0) { java -cp .\out Main }
```

**当前 Java 入口**　`Main.test_AccountBook()` 建立一个账本并添加四笔样例交易，打印早餐与时间样例。当前 `UI.start()` 已注释。现有核心类已包含双编号、增删改查、切换账本、逐笔余额与历史快照。数据库脚本与本机检查见 [MySQL 指引](sql/README.md)。CSV、Web 和 Java 的 JDBC 接入仍需联调。

## 分工与交付

|成员|负责范围|交付与答辩重点|
|---|---|---|
|韦凯明 · 75%|模型、编号、查询统计、控制台、存储、Web 前后端、日志和集成|解释一次操作如何影响指定账本，负责导出入口与 HTTP 下载响应|
|王华鑫 · 25%|CSV 格式化、文件输出、模块测试、跨端验收、报告和演示材料|讲清字段转义、金额精度与失败处理，展示自己编写的测试和实际导出结果|

### CSV 接口约定

韦凯明的调用方负责选择账本和筛选记录。王华鑫直接使用传入的 `List<Entry>`，维持原顺序、原编号，不能重新查询账本、改变交易内容或修改入参。王华鑫在默认包中新增 `src/CsvExporter.java` 和 `test/CsvExporterTest.java`。以下为双方约定的待实现方法签名。

```java
public static void write(List<Entry> entries, Writer out) throws IOException
public static void export(List<Entry> entries, Path file) throws IOException
```

- `write` 只写字符，不关闭调用方提供的流。`export` 打开并关闭自己创建的 UTF-8 文件流，复用同一套写入逻辑。
- 固定五列依次为账本编号、账目编号、类别、收支类型、金额。支出写正数，方向通过 `EXPENSE` 表达。金额通过 `get_amount().toPlainString()` 获取。
- 按[八项验收用例](docs/csv-handoff.md#验收清单)覆盖空表、顺序、中文、逗号、双引号、换行、历史快照、跨账本隔离和写入失败。示例数据须为虚构记录。
- 控制台和 Web 接口按双方进度分别联调。答辩演示模式由浏览器操作，终端展示实际处理过程。只记录已运行的结果，未接入项写明待联调。

## 提交与合并

`main` 保存稳定版本，`develop` 用于集成。王华鑫在 `feature/csv-export` 完成模块和测试，韦凯明审核后合并到 `develop`。若 GitHub 新建拉取请求时默认指向 main，请手动把 **base 设为 develop**。

在两个文件已经写好并通过自测后，检查差异再提交。尚无 test 文件夹时可先自己创建。

```powershell
git status -sb
git add -- src/CsvExporter.java test/CsvExporterTest.java test/AccountBookTest.java
git diff --cached
git commit -m "实现 CSV 导出并验证字段转义与金额格式"
git push -u origin feature/csv-export
```

后续在 GitHub 打开 [创建拉取请求](https://github.com/kikicrisk-gif/Java_comprehensive_work/compare/develop...feature/csv-export)。描述中写明个人改动、测试命令、实际输出和待联调项。报告、截图与脱敏样例可单独提交到 `docs/` 下。不要提交真实账目、数据库口令、个人配置、编译文件或整个任务包。

## 个人答辩

答辩表依据两个人实际完成的工作填写。各自保留「本人任务 → 文件与方法 → 输入和实测结果 → 提交编号」的记录。王华鑫负责验证 Web 下载结果，韦凯明负责实现 Web 下载接口。双方在同一版本上复测，并分别准备一次独立讲解与现场小改动。
