import java.io.IOException;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class CsvExporterTest {

    public static void main(String[] args) throws IOException {

        // 1. 创建一笔支出
        Entry breakfast = new Entry(
                1, 3, "早餐,\"牛奶\"",
                EntryType.EXPENSE,
                new BigDecimal("8.50"));

        // 2. 创建一笔收入
        Entry income = new Entry(
                1, 1, "兼职",
                EntryType.INCOME,
                new BigDecimal("120.00"));

        // 3. 将两笔账目放入集合
        List<Entry> entries = List.of(breakfast, income);

        // 4. 在内存中生成CSV数据
        StringWriter out = new StringWriter();

        CsvExporter.write(entries, out);

        // 5. 设置预期结果
        String header = "账本编号,账目编号,类别,收支类型,金额\r\n";

        String expected = header
                + "1,3,\"早餐,\"\"牛奶\"\"\",EXPENSE,8.50\r\n"
                + "1,1,兼职,INCOME,120.00\r\n";

        // 6. 检查CSV格式是否正确
        if (!expected.equals(out.toString())) {
            throw new AssertionError(
                    "CSV 格式错误，实际内容为\n" + out);
        }

        // 打印CSV内容
        System.out.print(out);

        // 7. 测试空集合
        StringWriter empty = new StringWriter();

        CsvExporter.write(List.of(), empty);

        if (!header.equals(empty.toString())) {
            throw new AssertionError("空表测试失败");
        }

        // 8. 每次测试创建独立的系统临时目录，避免依赖固定盘符
        Path dir = Files.createTempDirectory("csv-demo-");

        // 9. 设置文件名称，添加时间戳防止重名
        Path file = dir.resolve(
                "账目_" + System.currentTimeMillis() + ".csv");

        // 10. 导出CSV文件
        CsvExporter.export(entries, file);

        // 11. 重新读取文件，验证数据
        String actual = Files.readString(
                file, StandardCharsets.UTF_8);

        if (!expected.equals(actual)) {
            throw new AssertionError("文件内容与预期不一致");
        }

        // 12. 输出测试结果和文件位置
        System.out.println("测试通过，文件保存在 "
                + file.toAbsolutePath());
    }
}