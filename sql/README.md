# 单用户多账本 · MySQL 8.4

## 组长本机

在 项目根目录 打开 PowerShell，执行以下命令检查 3307 端口对应的本地实例。脚本会在需要时启动本项目数据库进程，不重置数据，不安装系统服务。项目路径和 MySQL 安装路径须保持不变。

```powershell
.\sql\check-local.ps1
```

若要交互练习，可在同一目录执行下列命令，然后输入 SELECT * FROM book_entry; 查看流水。退出客户端用 exit。

```powershell
& 'C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe' "--defaults-file=$PWD\data\mysql-demo\app.ini" account_book_demo
```

本机配置、随机口令和数据库文件都在忽略目录 data/mysql-demo。app.ini 是业务账号配置，admin.ini 仅供管理。不要提交或分享整个 data 目录、配置内容或错误日志。独立实例只监听 127.0.0.1，不随 Windows 自动启动。确认本项目实例后可正常停机。

```powershell
& 'C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqladmin.exe' "--defaults-file=$PWD\data\mysql-demo\admin.ini" shutdown
```

## 其他机器

CSV 和单元测试不依赖数据库。需要独立复现时，在自己的 MySQL 8.4 开发实例上确认 account_book_demo 库名未占用，用有建库权限的账号按 01-schema.sql、02-demo.sql、03-check.sql 顺序运行。02 只在没有账本时导入虚构数据。空库首次导入预期为 2 本、5 笔，余额 1073.80 和 440.10。03 中的时间示例使用初始账本 1。

## Java 对接约定

- JDBC 地址为 `jdbc:mysql://<host>:<port>/account_book_demo`，账号和口令由各自在仓库外配置。Java 当前仍为内存版，SQL 验证不代表 JDBC 已接通。
- 账本号由 AUTO_INCREMENT 分配。新增账目在同一连接开启事务，按 book_id 查询 next_entry_id FOR UPDATE，使用该编号插入，再将 next_entry_id 加一，成功提交，异常回滚。删除不回退计数。持久化后不再让 Java 和数据库分别分配同一个编号。
- book_entry 以 (book_id,entry_id) 为主键。查改删同时匹配两个编号。金额存正数，收支由 entry_type 决定，余额由本金和账目汇总计算。类别关键字只查 category。显示时间精确到分钟，查询下界包含，上界取结束分钟的下一分钟并排除。
- SQL 已增加 book_name，现有 Java 暂无该字段。接入时需补名称或生成默认名称，存入前校验金额精度和文本长度。
