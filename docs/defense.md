# 明早答辩 · 单用户多账本交接

本轮核对的是本地 develop 工作区。下表是分工和验收目标，打勾以实际运行结果为准。先交可独立运行的代码，再做联调和材料。没有账号注册、登录或共享账本。既有 ConsoleUI 保留，当前 Main 的菜单启动行已注释。

|负责人|计划工作量|本轮交付|文件范围|
|---|---:|---|---|
|韦凯明|75%|账本、账目、查询修正、MySQL 8.4、JDBC 事务、最小 Web 页面和接口、最终集成|原有 src/*.java、sql/、Web 资源、依赖配置|
|王华鑫|25%|CSV 导出 10%、JUnit 测试 10%、验收记录与个人讲解 5%|src/CsvExporter.java、test/CsvExporterTest.java、test/AccountBookTest.java、docs/verification.md、docs/samples/|

## 王华鑫先做这三项

1. **导出可独立运行**。复用已有工作，按 [CSV 细则](csv-handoff.md) 实现 write 和 export。文件固定五列，不加备注和时间。传入列表决定导出范围，不依赖数据库、网页或菜单。已有 main 自测可保留，JUnit 测试可另放 test/CsvExporterJUnitTest.java。
2. **用 JUnit Jupiter 验证导出与核心逻辑**。每个测试独立准备数据。用 StringWriter 比较内容，文件用 @TempDir，失败路径用 assertThrows。金额按 compareTo 比较数值，CSV 文本另核对小数位。按下表写可复现的断言，出错记录输入、预期、实际、提交号，交给对应负责人修复。不要为通过测试改业务类。
3. **提交最小证据**。在 docs/verification.md 写运行命令、实测通过数和失败数、修复前后结果，附一份虚构数据 CSV。待联调功能注明待测。已有材料直接复用，先不重画图、不录长视频。准备 1 分钟讲解一条包含逗号和双引号的记录如何写出、如何验证。

|测试目标|输入|预期结果|
|---|---|---|
|导出格式与资源|空列表、中文、逗号、双引号、换行、会抛 IOException 的 Writer|空表仅表头，特殊字符可还原，调用方的 Writer 不关闭，异常能传出|
|金额与快照|本金 1000.00，支出 8.50、15.80、21.90，收入 120.00，早餐改为 15.00|余额由 1073.80 变 1067.30，旧快照不变，ID、时间、备注保留|
|双账本隔离|两本各有编号 1，第一本删中间一笔后新增|另一本不变，原编号不重排，新编号不复用|
|参数与查询|金额 0、负数、空类别，查询金额 [8.50,21.90]，查询不存在的类别|非法新增抛异常，闭区间包含两端，查无结果得到只读空列表|
|时间边界|用 update_entry 把同一条记录的创建时间设为固定值分别测试。查询 08:00 到 12:00|07:59:59 排除，08:00 与 12:00:35 包含，12:01 排除。当前下界方向疑似写反，按预期写测试并反馈|

### 先核对版本再开发

从更新后的 develop 建 feature/csv-export，已有分支保留本人修改并同步最新接口。以同版 src 为准。若仓库还没有 note 参数，请让组长先同步源码。新版样例可直接生成数据。

```java
AccountBook book = new AccountBook(1, new BigDecimal("1000.00"));
Entry breakfast = book.add_entry("早餐", EntryType.EXPENSE, new BigDecimal("8.50"), "食堂");
List<Entry> rows = book.get_Entries();
```

使用 JDK 27、UTF-8、默认包。先将 JUnit Platform Console Standalone 1.14.4 放在仓库外，下面第一行改成自己的 jar 路径。可从 [Maven Central](https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/1.14.4/junit-platform-console-standalone-1.14.4.jar) 获取。已有 IDE 的 JUnit 5 环境也可直接运行测试类。

```powershell
$jar = "C:\tools\junit-platform-console-standalone-1.14.4.jar"
$build = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $build | Out-Null
$sources = (Get-ChildItem -Path .\src\*.java, .\test\*.java).FullName
javac -encoding UTF-8 -cp $jar -d $build $sources
if ($LASTEXITCODE -eq 0) {
    java -jar $jar execute --class-path $build --scan-class-path --fail-if-no-tests --details=summary
}
```

## 合并与演示

王华鑫先提交 CSV 和可运行测试，向 develop 提 PR，再补验收记录。韦凯明审核后接入导出，负责业务缺陷和数据库。不要上传 jar、数据库密码、个人配置或真实账单。组员可将本页交给自己的助手，按本人指示辅导和验收，只在本人文件范围内工作。

韦凯明优先演示创建两本 → 各记一笔 → 修改、查询、统计 → 重启读回 → 导出指定账本。先打通数据库读写再接页面。网页未完成时用本地 Java 入口展示实际跑通的功能。王华鑫可独立运行 JUnit 和 CSV 文件演示。双方使用同一版源码，区分已验证与待接入。课程知识点可从 Entry 封装和构造重载、枚举、泛型集合、异常、Writer 多态与文件 I/O、JDBC 事务逐项定位，具体以课程评分表为准。
