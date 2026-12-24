import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CsvExporterJUnitTest {

    // CSV固定表头
    private static final String HEADER =
            "账本编号,账目编号,类别,收支类型,金额\r\n";

    // T01：测试空列表
    @Test
    void testEmpty() throws IOException {

        StringWriter out = new StringWriter();

        CsvExporter.write(List.of(), out);

        assertEquals(HEADER, out.toString());
    }

    // T02：测试导出顺序及原始列表保护
    @Test
    void testOrder() throws IOException {

        Entry third = new Entry(
                1, 3, "早餐", EntryType.EXPENSE,
                new BigDecimal("8.50"), "学校食堂");

        Entry first = new Entry(
                1, 1, "兼职", EntryType.INCOME,
                new BigDecimal("120.00"), "校内兼职");

        List<Entry> entries =
                new ArrayList<>(List.of(third, first));

        StringWriter out = new StringWriter();

        CsvExporter.write(entries, out);

        String expected = HEADER
                + "1,3,早餐,EXPENSE,8.50\r\n"
                + "1,1,兼职,INCOME,120.00\r\n";

        assertEquals(expected, out.toString());

        // 检查原始集合有没有发生变化
        assertEquals(2, entries.size());
        assertSame(third, entries.get(0));
        assertSame(first, entries.get(1));
    }

    // T03：测试中文、金额精度和文件导出
    @Test
    void testAmounts(@TempDir Path dir) throws IOException {

        Entry breakfast = new Entry(
                1, 1, "早餐", EntryType.EXPENSE,
                new BigDecimal("8.50"), "学校食堂");

        Entry income = new Entry(
                1, 2, "兼职", EntryType.INCOME,
                new BigDecimal("120.00"), "校内兼职");

        Path file = dir.resolve("普通账目.csv");

        CsvExporter.export(
                List.of(breakfast, income), file);

        String actual = Files.readString(
                file, StandardCharsets.UTF_8);

        String expected = HEADER
                + "1,1,早餐,EXPENSE,8.50\r\n"
                + "1,2,兼职,INCOME,120.00\r\n";

        assertEquals(expected, actual);

        assertTrue(Files.exists(file));
    }

    // T04：测试英文逗号和双引号
    @Test
    void testQuotes() throws IOException {

        Entry entry = new Entry(
                1, 3, "餐饮,\"午餐\"",
                EntryType.EXPENSE,
                new BigDecimal("8.50"),
                "午餐消费");

        StringWriter out = new StringWriter();

        CsvExporter.write(List.of(entry), out);

        String expected = HEADER
                + "1,3,\"餐饮,\"\"午餐\"\"\",EXPENSE,8.50\r\n";

        assertEquals(expected, out.toString());
    }

    // T05：测试换行符和回车符
    @Test
    void testLineBreaks() throws IOException {

        Entry breakfast = new Entry(
                1, 1, "餐饮\n早餐",
                EntryType.EXPENSE,
                new BigDecimal("8.50"), "早餐");

        Entry lunch = new Entry(
                1, 2, "餐饮\r午餐",
                EntryType.EXPENSE,
                new BigDecimal("15.80"), "午餐");

        Entry dinner = new Entry(
                1, 3, "餐饮\r\n晚餐",
                EntryType.EXPENSE,
                new BigDecimal("21.90"), "晚餐");

        StringWriter out = new StringWriter();

        CsvExporter.write(
                List.of(breakfast, lunch, dinner), out);

        String expected = HEADER
                + "1,1,\"餐饮\n早餐\",EXPENSE,8.50\r\n"
                + "1,2,\"餐饮\r午餐\",EXPENSE,15.80\r\n"
                + "1,3,\"餐饮\r\n晚餐\",EXPENSE,21.90\r\n";

        assertEquals(expected, out.toString());
    }

    // T06：测试修改前后的历史快照
    @Test
    void testSnapshots(@TempDir Path dir) throws IOException {

        AccountBook book = new AccountBook(
                1, new BigDecimal("1000.00"));

        Entry breakfast = book.add_entry(
                "早餐", EntryType.EXPENSE,
                new BigDecimal("8.50"), "学校食堂");

        // 保存修改前的快照
        List<Entry> before = book.get_Entries();

        // 修改金额
        book.update_entry(
                breakfast.get_EntryID(),
                breakfast.Withamount(new BigDecimal("15.00")));

        List<Entry> after = book.get_Entries();

        Path oldFile = dir.resolve("修改前.csv");
        Path newFile = dir.resolve("修改后.csv");

        CsvExporter.export(before, oldFile);
        CsvExporter.export(after, newFile);

        String oldText = Files.readString(
                oldFile, StandardCharsets.UTF_8);

        String newText = Files.readString(
                newFile, StandardCharsets.UTF_8);

        assertEquals(
                HEADER + "1,1,早餐,EXPENSE,8.50\r\n",
                oldText);

        assertEquals(
                HEADER + "1,1,早餐,EXPENSE,15.00\r\n",
                newText);

        assertNotEquals(oldText, newText);
    }

    // T07：测试不同账本之间的数据隔离
    @Test
    void testSeparateBooks(@TempDir Path dir) throws IOException {

        AccountBook lifeBook = new AccountBook(
                1, new BigDecimal("1000.00"));

        AccountBook studyBook = new AccountBook(
                2, new BigDecimal("500.00"));

        lifeBook.add_entry(
                "早餐", EntryType.EXPENSE,
                new BigDecimal("8.50"), "学校食堂");

        studyBook.add_entry(
                "教材费", EntryType.EXPENSE,
                new BigDecimal("59.90"), "购买教材");

        Path lifeFile = dir.resolve("生活账本.csv");
        Path studyFile = dir.resolve("学习账本.csv");

        CsvExporter.export(lifeBook.get_Entries(), lifeFile);
        CsvExporter.export(studyBook.get_Entries(), studyFile);

        String lifeText = Files.readString(
                lifeFile, StandardCharsets.UTF_8);

        String studyText = Files.readString(
                studyFile, StandardCharsets.UTF_8);

        assertEquals(
                HEADER + "1,1,早餐,EXPENSE,8.50\r\n",
                lifeText);

        assertEquals(
                HEADER + "2,1,教材费,EXPENSE,59.90\r\n",
                studyText);
    }

    // T08：测试写入失败及重新导出
    @Test
    void testWriteFailure(@TempDir Path dir) throws IOException {

        AccountBook book = new AccountBook(
                1, new BigDecimal("1000.00"));

        Entry entry = book.add_entry(
                "早餐", EntryType.EXPENSE,
                new BigDecimal("8.50"), "异常测试");

        List<Entry> entries = book.get_Entries();

        // 故意指定不存在的文件夹
        Path file = dir.resolve("不存在的目录")
                .resolve("账目.csv");

        // 验证是否能够抛出异常
        IOException exception = assertThrows(
                IOException.class,
                () -> CsvExporter.export(entries, file));

        System.out.println("捕获异常："
                + exception.getClass().getSimpleName());

        // 检查原始数据是否保持不变
        assertFalse(Files.exists(file));
        assertEquals(1, book.get_count());
        assertSame(entry, book.search_entry(1));

        // 创建目录后重新导出
        Files.createDirectory(file.getParent());

        CsvExporter.export(entries, file);

        assertTrue(Files.exists(file));

        assertEquals(
                HEADER + "1,1,早餐,EXPENSE,8.50\r\n",
                Files.readString(file, StandardCharsets.UTF_8));
    }

    // T09：测试write方法不会关闭调用方的输出流
    @Test
    void testWriterNotClosed() throws IOException {

        class TrackingWriter extends StringWriter {

            boolean closed = false;

            @Override
            public void close() {
                closed = true;
            }
        }

        TrackingWriter out = new TrackingWriter();

        CsvExporter.write(List.of(), out);

        assertFalse(out.closed);
        assertEquals(HEADER, out.toString());
    }

    // T10：测试Writer异常能否向外传递
    @Test
    void testWriterException() {

        IOException expectedError =
                new IOException("模拟输出流写入失败");

        Writer brokenWriter = new Writer() {

            @Override
            public void write(char[] cbuf, int off, int len)
                    throws IOException {
                throw expectedError;
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        };

        IOException actualError = assertThrows(
                IOException.class,
                () -> CsvExporter.write(List.of(), brokenWriter));

        assertSame(expectedError, actualError);
    }

    // T11：测试同名文件保护
    @Test
    void testFileAlreadyExists(@TempDir Path dir)
            throws IOException {

        Path file = dir.resolve("已有文件.csv");

        Files.writeString(
                file, "原始内容", StandardCharsets.UTF_8);

        assertThrows(
                java.nio.file.FileAlreadyExistsException.class,
                () -> CsvExporter.export(List.of(), file));

        // 确认已有文件没有被覆盖
        assertEquals("原始内容",
                Files.readString(file, StandardCharsets.UTF_8));
    }
}