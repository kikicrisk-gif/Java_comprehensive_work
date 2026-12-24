import java.io.IOException;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvExporterTest {
    private static final String HEADER = "账本编号,账目编号,类别,收支类型,金额\r\n";

    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("csv-demo-");
        System.out.println("本次测试目录 " + dir.toAbsolutePath());

        testEmpty(dir);
        testOrder(dir);
        testAmounts(dir);
        testQuotes(dir);
        testLineBreaks(dir);
        testSnapshots(dir);
        testSeparateBooks(dir);
        testWriteFailure(dir);

        System.out.println("T01～T08 全部通过，CSV 文件保存在 " + dir.toAbsolutePath());
    }

    // 同一份预期文本分别核对内存输出和 UTF-8 文件，保留所有换行和小数位。
    private static void checkCsv(Path dir, String name, List<Entry> entries,
                                 String expectedRows) throws IOException {
        String expected = HEADER + expectedRows;
        StringWriter out = new StringWriter();
        CsvExporter.write(entries, out);
        checkText(name + " 内存输出", expected, out.toString());

        Path file = dir.resolve(name + ".csv");
        CsvExporter.export(entries, file);
        checkText(name + " 文件读回", expected, Files.readString(file, StandardCharsets.UTF_8));
    }

    private static void checkText(String label, String expected, String actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + " 不符合预期\n预期内容\n" + expected
                    + "\n实际内容\n" + actual);
        }
    }

    private static void testEmpty(Path dir) throws IOException {
        checkCsv(dir, "T01-空表", List.of(), "");
        System.out.println("T01 通过：空表只有表头");
    }

    private static void testOrder(Path dir) throws IOException {
        Entry third = new Entry(1, 3, "早餐",
                EntryType.EXPENSE, new BigDecimal("8.50"),"学校食堂");
        Entry first = new Entry(1, 1, "兼职",
                EntryType.INCOME, new BigDecimal("120.00"),"校内兼职");
        // 模拟调用方筛掉编号 2 后传入的可修改列表。
        List<Entry> selected = new ArrayList<>(List.of(third, first));
        checkCsv(dir, "T02-筛选顺序", selected,
                "1,3,早餐,EXPENSE,8.50\r\n1,1,兼职,INCOME,120.00\r\n");

        // Entry 不可变，直接核对对象引用可以发现同编号的记录被替换。
        if (selected.size() != 2 || selected.get(0) != third || selected.get(1) != first) {
            throw new AssertionError("T02 导出改变了原列表的大小、顺序或记录");
        }
        System.out.println("T02 通过：保留编号 3、1 的顺序，原列表不变");
    }

    private static void testAmounts(Path dir) throws IOException {
        Entry breakfast = new Entry(1, 1, "早餐", EntryType.EXPENSE, new BigDecimal("8.50"),"学校食堂");
        Entry income = new Entry(1, 2, "兼职", EntryType.INCOME, new BigDecimal("120.00"),"校内兼职");
        checkCsv(dir, "T03-普通账目", List.of(breakfast, income),
                "1,1,早餐,EXPENSE,8.50\r\n1,2,兼职,INCOME,120.00\r\n");
        System.out.println("T03 通过：中文和金额 8.50、120.00 正确，支出保留正数");
    }

    private static void testQuotes(Path dir) throws IOException {
        Entry lunch = new Entry(1, 3, "餐饮,\"午餐\"", EntryType.EXPENSE, new BigDecimal("8.50"),"午餐消费");
        Entry income = new Entry(1, 1, "兼职", EntryType.INCOME, new BigDecimal("120.00"),"兼职收入");
        checkCsv(dir, "T04-特殊字符", List.of(lunch, income),
                "1,3,\"餐饮,\"\"午餐\"\"\",EXPENSE,8.50\r\n1,1,兼职,INCOME,120.00\r\n");
        System.out.println("T04 通过：英文逗号和双引号正确转义");
    }

    private static void testLineBreaks(Path dir) throws IOException {
        // 类别中的换行属于字段内容，不能按文件行数统计记录。
        Entry breakfast = new Entry(1, 1, "餐饮\n早餐", EntryType.EXPENSE, new BigDecimal("8.50"),"早餐消费");
        Entry lunch = new Entry(1, 2, "餐饮\r午餐", EntryType.EXPENSE, new BigDecimal("15.80"),"午餐消费");
        Entry dinner = new Entry(1, 3, "餐饮\r\n晚餐", EntryType.EXPENSE, new BigDecimal("21.90"),"晚餐消费");
        checkCsv(dir, "T05-换行", List.of(breakfast, lunch, dinner),
                "1,1,\"餐饮\n早餐\",EXPENSE,8.50\r\n"
                        + "1,2,\"餐饮\r午餐\",EXPENSE,15.80\r\n"
                        + "1,3,\"餐饮\r\n晚餐\",EXPENSE,21.90\r\n");
        System.out.println("T05 通过：类别内的换行和回车原样保留");
    }

    private static void testSnapshots(Path dir) throws IOException {
        Entry breakfast = new Entry(1, 1, "早餐", EntryType.EXPENSE, new BigDecimal("8.50"),"学校食堂");
        List<Entry> current = new ArrayList<>(List.of(breakfast));
        List<Entry> before = List.copyOf(current);
        current.set(0, breakfast.Withamount(new BigDecimal("15.00")));

        // Entry.equals 仅比较双编号，所以直接比较导出文本里的金额。
        checkCsv(dir, "T06-修改前", before, "1,1,早餐,EXPENSE,8.50\r\n");
        checkCsv(dir, "T06-修改后", current, "1,1,早餐,EXPENSE,15.00\r\n");
        System.out.println("T06 通过：同一笔账目在旧快照中为 8.50，修改后为 15.00");
    }

    private static void testSeparateBooks(Path dir) throws IOException {
        Entry life = new Entry(1, 1, "早餐", EntryType.EXPENSE, new BigDecimal("8.50"),"生活支出");
        Entry study = new Entry(2, 1, "教材费", EntryType.EXPENSE, new BigDecimal("59.90"),"购买教材");
        checkCsv(dir, "T07-生活账本", List.of(life), "1,1,早餐,EXPENSE,8.50\r\n");
        checkCsv(dir, "T07-学习账本", List.of(study), "2,1,教材费,EXPENSE,59.90\r\n");
        System.out.println("T07 通过：两本账的账目编号均为 1，文件各含本账本的一条记录");
    }

    private static void testWriteFailure(Path dir) throws IOException {
        Entry breakfast = new Entry(1, 1, "早餐", EntryType.EXPENSE, new BigDecimal("8.50"),"异常测试");
        List<Entry> entries = new ArrayList<>(List.of(breakfast));
        Path file = dir.resolve("T08-重试").resolve("账目.csv");

        // 第一次故意不建父目录，验证真实写入错误能传回调用方。
        try {
            CsvExporter.export(entries, file);
            throw new AssertionError("T08 父目录不存在时应抛出 IOException");
        } catch (IOException e) {
            System.out.println("T08 捕获预期写入异常 " + e.getClass().getSimpleName());
        }
        if (Files.exists(file) || entries.size() != 1 || entries.get(0) != breakfast) {
            throw new AssertionError("T08 写入失败后留下了文件或改变了原数据");
        }

        Files.createDirectory(file.getParent());
        CsvExporter.export(entries, file);
        checkText("T08 重试", HEADER + "1,1,早餐,EXPENSE,8.50\r\n",
                Files.readString(file, StandardCharsets.UTF_8));
        System.out.println("T08 通过：原数据未变，创建父目录后重新导出成功");
    }
}
