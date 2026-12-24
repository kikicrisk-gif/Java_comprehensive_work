import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AccountBookTest {

    // 创建测试账本，每次调用都返回一个新对象
    private AccountBook createBook() {

        AccountBook book = new AccountBook(
                1, new BigDecimal("1000.00"));

        book.add_entry(
                "早餐", EntryType.EXPENSE,
                new BigDecimal("8.50"), "学校食堂");

        book.add_entry(
                "午餐", EntryType.EXPENSE,
                new BigDecimal("15.80"), "学校食堂");

        book.add_entry(
                "晚餐", EntryType.EXPENSE,
                new BigDecimal("21.90"), "学校食堂");

        book.add_entry(
                "兼职收入", EntryType.INCOME,
                new BigDecimal("120.00"), "校内兼职");

        return book;
    }

    // 金额比较，忽略小数位数不同造成的影响
    private void assertMoney(String expected, BigDecimal actual) {

        assertNotNull(actual);

        assertEquals(
                0,
                new BigDecimal(expected).compareTo(actual),
                "预期金额为 " + expected + "，实际金额为 " + actual);
    }

    // A01：测试总收入、总支出和当前余额
    @Test
    void testCalculateBalance() {

        AccountBook book = createBook();

        AccountSunmmary summary = book.culculate();

        assertMoney("120.00", summary.get_total_income());

        assertMoney("46.20", summary.get_total_expense());

        assertMoney("1073.80", summary.get_balance());

        assertEquals(4, book.get_count());

        assertEquals(4, summary.get_Details().size());

        // 验证每笔交易后的余额
        assertMoney("991.50",
                summary.get_Details().get(0).get_balanceAfter());

        assertMoney("975.70",
                summary.get_Details().get(1).get_balanceAfter());

        assertMoney("953.80",
                summary.get_Details().get(2).get_balanceAfter());

        assertMoney("1073.80",
                summary.get_Details().get(3).get_balanceAfter());
    }

    // A02：测试修改金额和历史快照
    @Test
    void testUpdateAndSnapshot() {

        AccountBook book = createBook();

        // 保存修改之前的数据
        AccountSunmmary oldSummary = book.culculate();

        List<Entry> oldEntries = book.get_Entries();

        Entry oldEntry = book.search_entry(1);

        LocalDateTime oldTime = oldEntry.getCreateTime();

        String oldNote = oldEntry.get_note();

        // 将早餐金额修改为15元
        Entry updated = oldEntry.Withamount(
                new BigDecimal("15.00"));

        book.update_entry(1, updated);

        Entry newEntry = book.search_entry(1);

        AccountSunmmary newSummary = book.culculate();

        // 验证修改后的金额和余额
        assertMoney("15.00", newEntry.get_amount());

        assertMoney("52.70", newSummary.get_total_expense());

        assertMoney("1067.30", newSummary.get_balance());

        // 验证旧快照没有发生变化
        assertMoney("1073.80", oldSummary.get_balance());

        assertMoney("8.50", oldEntries.get(0).get_amount());

        assertMoney("8.50",
                oldSummary.get_Details().get(0)
                        .get_Entry().get_amount());

        // 验证编号、创建时间和备注保持不变
        assertEquals(oldEntry.get_BookID(),
                newEntry.get_BookID());

        assertEquals(oldEntry.get_EntryID(),
                newEntry.get_EntryID());

        assertEquals(oldTime, newEntry.getCreateTime());

        assertEquals(oldNote, newEntry.get_note());

        assertEquals("学校食堂", newEntry.get_note());

        // 修改后产生了新的账目对象
        assertNotSame(oldEntry, newEntry);
    }

    // A03：测试两个账本的数据隔离
    @Test
    void testBookIsolation() {

        AccountBook lifeBook = createBook();

        AccountBook studyBook = new AccountBook(
                2, new BigDecimal("500.00"));

        Entry studyEntry = studyBook.add_entry(
                "教材费", EntryType.EXPENSE,
                new BigDecimal("59.90"), "购买教材");

        // 两个账本中的第一笔账目编号均为1
        assertEquals(1,
                lifeBook.search_entry(1).get_EntryID());

        assertEquals(1, studyEntry.get_EntryID());

        // 账本编号不同
        assertEquals(1, lifeBook.get_BookID());

        assertEquals(2, studyBook.get_BookID());

        // 修改生活账本
        lifeBook.delete_entry(2);

        lifeBook.add_entry(
                "水果", EntryType.EXPENSE,
                new BigDecimal("10.00"), "购买苹果");

        // 检查学习账本不受影响
        assertEquals(1, studyBook.get_count());

        assertSame(studyEntry,
                studyBook.search_entry(1));

        assertMoney("59.90",
                studyBook.search_entry(1).get_amount());

        assertMoney("440.10",
                studyBook.culculate().get_balance());
    }

    // A04：测试删除账目后编号不重排、不复用
    @Test
    void testEntryIdAllocation() {

        AccountBook book = createBook();

        // 删除编号为2的账目
        Entry deleted = book.delete_entry(2);

        assertNotNull(deleted);

        assertEquals(2, deleted.get_EntryID());

        assertNull(book.search_entry(2));

        assertEquals(3, book.get_count());

        // 新增账目
        Entry newEntry = book.add_entry(
                "水果", EntryType.EXPENSE,
                new BigDecimal("10.00"), "购买苹果");

        // 新编号应该为5
        assertEquals(5, newEntry.get_EntryID());

        List<Entry> entries = book.get_Entries();

        assertEquals(4, entries.size());

        assertEquals(1, entries.get(0).get_EntryID());
        assertEquals(3, entries.get(1).get_EntryID());
        assertEquals(4, entries.get(2).get_EntryID());
        assertEquals(5, entries.get(3).get_EntryID());
    }

    // A05：测试金额为0和负数
    @ParameterizedTest
    @ValueSource(strings = {"0.00", "-8.50"})
    void testInvalidAmount(String amount) {

        AccountBook book = new AccountBook(
                1, new BigDecimal("1000.00"));

        assertThrows(
                IllegalArgumentException.class,
                () -> book.add_entry(
                        "早餐",
                        EntryType.EXPENSE,
                        new BigDecimal(amount),
                        "非法金额测试"));

        // 非法操作不能产生新账目
        assertEquals(0, book.get_count());

        assertMoney("1000.00",
                book.culculate().get_balance());

        // 非法操作不能消耗账目编号
        Entry valid = book.add_entry(
                "早餐", EntryType.EXPENSE,
                new BigDecimal("8.50"), "正常账目");

        assertEquals(1, valid.get_EntryID());
    }

    // A06：测试空类别
    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void testInvalidCategory(String category) {

        AccountBook book = new AccountBook(
                1, new BigDecimal("1000.00"));

        assertThrows(
                IllegalArgumentException.class,
                () -> book.add_entry(
                        category,
                        EntryType.EXPENSE,
                        new BigDecimal("8.50"),
                        "空类别测试"));

        assertEquals(0, book.get_count());

        assertMoney("1000.00",
                book.culculate().get_balance());
    }

    // A07：测试金额范围查询
    @Test
    void testSearchByAmount() {

        AccountBook book = createBook();

        // 再添加一笔低于下限的账目
        book.add_entry(
                "饮料", EntryType.EXPENSE,
                new BigDecimal("5.00"), "金额边界测试");

        List<Entry> result = book.searByAmount(
                new BigDecimal("8.50"),
                new BigDecimal("21.90"));

        // 闭区间应当包含上下边界
        assertEquals(3, result.size());

        assertMoney("8.50", result.get(0).get_amount());

        assertMoney("15.80", result.get(1).get_amount());

        assertMoney("21.90", result.get(2).get_amount());

        // 查询不能改变原始账目数量
        assertEquals(5, book.get_count());
    }

    // A08：测试非法金额查询范围
    @Test
    void testInvalidAmountRange() {

        AccountBook book = createBook();

        // 最小值大于最大值
        assertThrows(
                IllegalArgumentException.class,
                () -> book.searByAmount(
                        new BigDecimal("100.00"),
                        new BigDecimal("10.00")));

        // 最小金额为负数
        assertThrows(
                IllegalArgumentException.class,
                () -> book.searByAmount(
                        new BigDecimal("-1.00"),
                        new BigDecimal("100.00")));

        // 金额为空
        assertThrows(
                IllegalArgumentException.class,
                () -> book.searByAmount(
                        null,
                        new BigDecimal("100.00")));

        assertEquals(4, book.get_count());
    }

    // A09：查询不存在的类别并验证只读集合
    @Test
    void testSearchMissingCategory() {

        AccountBook book = createBook();

        List<Entry> result =
                book.searchByCategory("不存在的类别");

        // 应该返回空列表
        assertNotNull(result);

        assertTrue(result.isEmpty());

        // 查询结果不能被外部修改
        assertThrows(
                UnsupportedOperationException.class,
                () -> result.add(book.search_entry(1)));

        assertEquals(4, book.get_count());
    }

    // A10：测试时间查询边界
    @ParameterizedTest
    @CsvSource({
            "07:59:59, false",
            "08:00:00, true",
            "10:30:00, true",
            "12:00:35, true",
            "12:01:00, false"
    })
    void testTimeBoundary(
            String time,
            boolean expected) {

        AccountBook book = new AccountBook(
                1, new BigDecimal("1000.00"));

        Entry original = book.add_entry(
                "早餐", EntryType.EXPENSE,
                new BigDecimal("8.50"), "时间测试");

        // 固定日期，避免受到实际运行时间影响
        LocalDate date = LocalDate.of(2026, 12, 24);

        LocalDateTime createTime =
                LocalDateTime.of(date, LocalTime.parse(time));

        // 使用七参数构造方法指定创建时间
        Entry fixedEntry = new Entry(
                original.get_BookID(),
                original.get_EntryID(),
                original.get_category(),
                original.get_type(),
                original.get_amount(),
                original.get_note(),
                createTime);

        // 使用相同编号更新原记录
        book.update_entry(
                original.get_EntryID(), fixedEntry);

        LocalDateTime beginning =
                date.atTime(8, 0);

        LocalDateTime end =
                date.atTime(12, 0);

        List<Entry> result =
                book.searByTime(beginning, end);

        // 根据规定的时间范围验证查询结果
        assertEquals(
                expected ? 1 : 0,
                result.size(),
                "时间边界测试失败，当前时间为 " + time);

        if (expected) {
            assertEquals(
                    createTime,
                    result.get(0).getCreateTime());
        }
    }
}