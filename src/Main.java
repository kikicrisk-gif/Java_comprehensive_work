import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import javax.print.DocFlavor.INPUT_STREAM;

public class Main {

    public static void main(String[] arsg) {
        Main.test_AccountBook();
    }

    public static void test_AccountBook() {
        // test1
        AccountBookManager manager = new AccountBookManager();
        AccountBook lifeBook = manager.create_AccountBook(new BigDecimal("1000.00"));
        // System.out.println(lifeBook.get_BookID());
        Entry breakfirst = lifeBook.add_entry("早餐", EntryType.EXPENSE, new BigDecimal("8.50"), "食堂豆浆");
        lifeBook.add_entry("午餐", EntryType.EXPENSE, new BigDecimal("15.80"), "");
        lifeBook.add_entry("晚餐", EntryType.EXPENSE, new BigDecimal("21.90"), "");
        lifeBook.add_entry("兼职收入", EntryType.INCOME, new BigDecimal("120.00"), "");
        System.out.println(breakfirst);

        // 测试LocalDate
        System.out.println(breakfirst.getCreateTime());

        Entry test = new Entry(
                1, 100, "早餐",
                EntryType.EXPENSE,
                new BigDecimal("8.50"),
                breakfirst.get_note(),
                breakfirst.getCreateTime());

        System.out.println(test.getCreateTime());

        // 测试ConsoleUI
        Scanner scanner = new Scanner(System.in, System.getProperty("stdin.encoding", "UTF-8"));
        ConsoleUI UI = new ConsoleUI(scanner, manager);
        // UI.start();
        // 测试scanner交互
        /*
         * Scanner scanner = new Scanner(System.in, System.getProperty("stdin.encoding",
         * "UTF-8"));
         * EntryType type = InputUtil.readEntryType(scanner, "请输入账目类型");
         * String category = InputUtil.readString(scanner,"请输入账目类别:");
         * BigDecimal scanner_amout = InputUtil.readBigDecimal(scanner,"请输入金额:");
         * lifeBook.add_entry(category,type, scanner_amout, "");
         */
        // lifeBook.printBook();

        /*
         * 测试账本对象CURD
         * lifeBook.printBook();
         * Entry updated = breakfirst.Withamount(new BigDecimal("18.0"));
         * lifeBook.update_entry(breakfirst.get_EntryID(), updated);
         * 
         * lifeBook.printBook();
         * System.out.println(lifeBook.get_Entries().get(0).get_amount());
         * Entry search_test = lifeBook.search_entry(3);
         * System.out.println(search_test.toString());
         * Entry delete_test = lifeBook.delete_entry(4);
         * System.out.println(delete_test.toString());
         */
        // test2

        // AccountBook studyBook =manager.create_AccountBook(new BigDecimal("500.00"));
        // System.out.println(studyBook.get_BookID());
        // studyBook.add_entry("教材费", EntryType.EXPENSE, new BigDecimal("59.9"), "");
        // studyBook.printBook();
    }

}
