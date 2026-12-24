# CSV 导出与账本业务验收记录

**验收人** 王华鑫　·　**分支** `feature/csv-export`　·　**状态** CSV 测试通过，时间查询待修复

两次 IDEA 运行合计执行 **27 个 JUnit 用例，24 个通过，3 个失败**。失败集中在同一个时间查询方法。查询 08:00 至 12:00 时，系统误收了开始前一秒的记录，漏掉了区间内及结束分钟内的两条记录。

| 测试范围 | 执行 | 通过 | 失败 | 依据 |
|---|---:|---:|---:|---|
| [CSV 导出](../test/CsvExporterJUnitTest.java) | 11 | 11 | 0 | IDEA 类级运行结果 |
| [账本业务](../test/AccountBookTest.java) | 16 | 13 | 3 | IDEA 类级运行结果和断言日志 |
| **JUnit 合计** | **27** | **24** | **3** | 参数化测试按每组输入计数 |

[原有的 main 自测](../test/CsvExporterTest.java) 另行运行，T01～T08 全部通过，退出代码为 0。它与 JUnit 覆盖的场景有重叠，未计入上表。

**版本与环境**　账本业务源码来自 `9c56213`，合并基线为 `f948b7d`。本轮使用工作区中的测试文件。环境为 Windows、IntelliJ IDEA、Temurin JDK 25、UTF-8、JUnit Jupiter，项目使用 JUnit Platform Console Standalone 1.14.4。答辩清单指定的 JDK 27 环境待复测。

## BUG-001　时间范围查询下界方向错误

**位置**　[AccountBook.searByTime()](../src/AccountBook.java#L164) 第 164 行。失败断言位于 [AccountBookTest.testTimeBoundary()](../test/AccountBookTest.java#L405) 第 405 行。业务修复由韦凯明负责，王华鑫负责复测。

### 如何复现

1. 在 IDEA 中运行 `AccountBookTest.testTimeBoundary`。五组参数各自新建本金 1000.00 元的账本，添加一笔 8.50 元的早餐支出。
2. 固定日期为 2026-12-24，使用带创建时间的构造方法和 `update_entry()` 替换同编号的记录。每次只改变时间，账本中只有这一条记录。
3. 用 08:00 和 12:00 调用 `searByTime()`。按[答辩清单](defense.md)，结束时间包含整分钟，有效范围为 `[08:00:00, 12:01:00)`。用返回条数核对是否命中，命中时再核对创建时间。

| 创建时间 | 检查位置 | 预期条数 | 实际条数 | 判定 |
|---|---|---:|---:|---|
| 07:59:59 | 开始前一秒 | 0 | 1 | 失败，误收 |
| 08:00:00 | 起始时刻 | 1 | 1 | 通过 |
| 10:30:00 | 区间内部 | 1 | 0 | 失败，漏查 |
| 12:00:35 | 结束分钟内 | 1 | 0 | 失败，漏查 |
| 12:01:00 | 下一分钟起点 | 0 | 0 | 通过 |

**定位依据**　`!beginning.isBefore(i.getCreateTime())` 表达的是开始时间大于等于记录时间，即记录时间小于等于开始时间。需求要求记录时间大于等于开始时间。两种条件在恰好 08:00 时都成立，因此只测起始时刻会漏掉这个问题。账目打印只显示到分钟，表中的秒值取自参数化输入及断言日志。

| 复测项目 | 修复前 | 修复后 |
|---|---|---|
| 固定时间的五组参数 | 2 通过，3 失败 | 待测 |
| 账本业务测试 | 13 通过，3 失败 | 待测 |
| 全部 JUnit 测试 | 24 通过，3 失败 | 待测 |

组长修复后，记录修复提交号，保留原断言重跑五组时间参数，再运行两个完整测试类。复测时核对返回条数依次为 0、1、1、1、0，并填写实际结果。

## CSV 导出与虚构样例

[CsvExporter](../src/CsvExporter.java) 按调用方传入的顺序输出账本编号、账目编号、类别、收支类型和金额。UTF-8 文件不带 BOM，记录以 CRLF 结束。时间和备注保留在账目对象中，CSV 仍为五列。

| 样例 | 输入 | 实测输出 |
|---|---|---|
| [空表](samples/empty.csv) | 空列表 | 仅有表头 |
| [普通账目](samples/ordinary.csv) | 早餐支出 8.50、兼职收入 120.00 | 中文正确，金额分别为 8.50 和 120.00 |
| [特殊字符](samples/special.csv) | 编号 3 的类别为 `餐饮,"午餐"`，随后是编号 1 的兼职 | 保留 3、1 的顺序，类别输出为 `"餐饮,""午餐"""` |

三份样例取自 `CsvExporterTest` 的 T01、T03、T04 实际输出。按 UTF-8 文本查看能直接核对小数位及引号。

| JUnit 编号 | 检查内容 | 实测结果 |
|---|---|---|
| T01～T03 | 空表、筛选顺序、原始对象、中文、金额与文件读回 | 3 项通过，保留编号和金额的小数位 |
| T04～T05 | 逗号、双引号，以及类别中的 LF、CR、CRLF | 2 项通过，完整文本匹配预期 |
| T06～T07 | 修改前后两份快照、不同账本同编号记录 | 2 项通过，原金额 8.50、新金额 15.00，各文件只含指定账本的数据 |
| T08 | 缺失父目录后重试 | 捕获预期的 `NoSuchFileException`，账目未变，创建目录后文件读回正确 |
| T09～T11 | 外部 Writer 的关闭权、写入异常传递、同名文件保护 | 3 项通过，调用方的流保持打开，原异常传出，旧文件内容保留 |

## 账本业务的其他检查

| JUnit 编号 | 输入与验收点 | 实测结果 |
|---|---|---|
| A01 | 本金 1000.00，支出 8.50、15.80、21.90，收入 120.00 | 总支出 46.20，余额依次为 991.50、975.70、953.80、1073.80 |
| A02 | 保存快照后把早餐从 8.50 改为 15.00 | 旧余额 1073.80，新余额 1067.30，原编号、创建时间和备注保留 |
| A03～A04 | 两本各有编号 1，生活账本删除编号 2 后新增 | 生活账本编号为 1、3、4、5，学习账本仍有一条教材费 59.90，余额 440.10 |
| A05～A06 | 金额 0.00、-8.50，类别为空串、纯空格 | 4 组均抛出预期异常，未新增账目，余额不变 |
| A07～A08 | 查询金额闭区间 [8.50, 21.90]，再测试上下限倒置、负下限和空下限 | 返回 8.50、15.80、21.90，非法范围抛出预期异常 |
| A09 | 查询不存在的类别并尝试追加记录 | 返回只读空列表，追加操作抛出 `UnsupportedOperationException` |

金额业务断言用 `BigDecimal.compareTo()` 比较数值。CSV 测试另行比较字符串，能发现 8.50 被输出成 8.5 的格式错误。

## 复现命令

本轮统计来自 IDEA 中分别运行两个 JUnit 类的结果。以下 PowerShell 命令供在仓库根目录复测。先将 `JUNIT_JAR` 环境变量设为仓库外的 JUnit Platform Console Standalone 1.14.4 文件路径。编译产物放在临时目录。

```powershell
$jar = $env:JUNIT_JAR
if (!$jar -or !(Test-Path -LiteralPath $jar -PathType Leaf)) {
    throw '请设置 JUNIT_JAR 指向本地 JUnit 独立版 JAR 文件'
}
java -version
javac -version
$build = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $build | Out-Null
$sources = (Get-ChildItem -Path .\src\*.java, .\test\*.java).FullName
javac -encoding UTF-8 -cp $jar -d $build $sources
if ($LASTEXITCODE -ne 0) { throw '编译失败' }

java -cp $build CsvExporterTest
if ($LASTEXITCODE -ne 0) { throw 'CSV 自测失败' }

java -jar $jar execute --class-path $build --select-class CsvExporterJUnitTest --select-class AccountBookTest --fail-if-no-tests --details=tree
```

## 答辩演示与待联调项

展示 [特殊字符样例](samples/special.csv) 的第一条账目。类别里的逗号容易被识别成分隔符，所以 `escape()` 给整个字段加引号，并把内部双引号写两次。这样读取时类别仍占一列。用 `StringWriter` 先核对内存文本，再用同一套 `write()` 逻辑输出文件，按 UTF-8 读回比较。若内存正确但文件不符，优先排查文件写入和读取过程。

控制台与 Web 下载的一致性、数据库重启后的读回结果均待联调。联调时使用同一账本、相同筛选条件和排序，对比两端 CSV 的五列内容和顺序，并核对导出前后的账目条数与余额。

