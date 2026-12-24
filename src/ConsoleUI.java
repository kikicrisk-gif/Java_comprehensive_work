import java.math.BigDecimal;
import java.util.Scanner;

import javax.print.DocFlavor.INPUT_STREAM;

public class ConsoleUI {
    private final Scanner scanner;
    private final AccountBookManager manager;
    private final static String[] choice = { "添加账目", "查询账目", "修改账目", "删除账目", "查看流水", "查看统计", "创建账本", "切换账本" };

    public ConsoleUI(Scanner scanner, AccountBookManager manager) {
        this.scanner = scanner;
        this.manager = manager;
    }

    private void showMenu() {
        System.out.println("=".repeat(60));
        System.out.printf("%15s ", "个人记账管理系统" );
        System.out.println("=".repeat(60));
        for (int i = 0; i < choice.length; i++) {
            System.out.println((i+1) + "." + choice[i]);
        }
        System.out.println("0.退出系统");

    }

    public void showPart(int i) {
        System.out.println("=".repeat(60));
        System.out.println("正在进行" + choice[i -1]);
    }

    public void start() {
        while (true) {
            try {
                showMenu();
                int n = InputUtil.readInt(scanner, "请选择要进行的操作:");
                if (n == 0) {
                    return;
                }
                if (n < 1 || n > choice.length) {
                    System.out.println("输入错误数字，请重新输入");
                    continue;
                }
                showPart(n);
                switch (n) {
                    case 1 -> addEntry();
                    case 2 -> searchEntry();
                    case 3 -> updateEntry();
                    case 4 -> deleteEntry();
                    case 5 -> showDetails();
                    case 6 -> showSummary();
                    case 7 -> createBook();
                    case 8 -> switchBook();
                }
            } catch (IllegalStateException | IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void addEntry() {
        AccountBook book = manager.requireAccountBook();
        EntryType type = InputUtil.readEntryType(scanner, "请输入账目类型:");
        String category = InputUtil.readString(scanner, "请输入账目类别:");
        BigDecimal amount = InputUtil.readBigDecimal(scanner, "请输入账目金额:");
        String note = InputUtil.readNote(scanner, true);
        Entry i = book.add_entry(category, type, amount, note);
        System.out.println("添加成功");
        System.out.println(i.toString());
    }

    private void createBook() {
        BigDecimal capital = InputUtil.readBigDecimal(scanner, "请输入本金");
        AccountBook book = manager.create_AccountBook(capital);
        System.out.println("账目创建成功！");
        System.out.println("账本编号为：" + book.get_BookID());
    }

    private void searchEntry() {
        AccountBook book = manager.requireAccountBook();
        int searchid = InputUtil.readInt(scanner, "请输入要查看的账目编号");

        Entry i = book.search_entry(searchid);
        if (i == null){
            System.out.println("所要查找账目不存在");
            return ;
        }
        System.out.println("所查找账目为：" + i.toString());

    }

    private void updateEntry() {
        AccountBook book = manager.requireAccountBook();
        int EntryID = InputUtil.readInt(scanner, "请输入要更新的账目编号:");
        Entry olded = book.search_entry(EntryID);
        if(olded == null){
            System.out.println("要更新账目不存在");
            return ;
        }
        System.out.println(olded.toString());
        EntryType type = InputUtil.readEntryType(scanner, "请输入新的账目类型:");
        String category = InputUtil.readString(scanner, "请输入新的账目类别:");
        BigDecimal amount = InputUtil.readBigDecimal(scanner, "请输入新的账目金额:");
        Entry updated = olded.Withtype(type).Withcategory(category).Withamount(amount);
        book.update_entry(EntryID, editNote(updated));

    }

    private Entry editNote(Entry entry) {
        while (true) {
            System.out.println("当前备注：" + entry.getDisplayNote());
            System.out.println("回车保留原备注，输入 1 清空，输入 2 重写：");
            switch (scanner.nextLine().strip()) {
                case "" -> { return entry; }
                case "1" -> { return entry.Withnote(""); }
                case "2" -> { return entry.Withnote(InputUtil.readNote(scanner, false)); }
                default -> System.out.println("无效指令，请重新选择");
            }
        }
    }

    private void deleteEntry() {
        AccountBook book = manager.requireAccountBook();
        int EntryID = InputUtil.readInt(scanner, "请输入要删除的账目编号");
        Entry i = book.delete_entry(EntryID);
        if (i == null){
            System.out.println("所要删除账目不存在");
            return ;
        }
        System.out.println("删除成功,删除账目为：" + i.toString());
    }

    private void showDetails() {
        AccountBook book = manager.requireAccountBook();

        book.printBook();
    }

    private void showSummary() {
        AccountBook book = manager.requireAccountBook();
        AccountSunmmary sunmmary = book.culculate();
        System.out.println("当前余额：" + sunmmary.get_balance());
        System.out.println("总支出：" + sunmmary.get_total_expense());
        System.out.println("总收入：" + sunmmary.get_total_income());
        System.out.println("交易次数：" + book.get_count());
        
    }

    private void switchBook() {

        System.out.println("当前可用账本：");

        for (AccountBook book : manager.get_Books()) {

            System.out.printf(
                    "账本编号：%d | 账目数量：%d | 当前余额：%.2f%n",
                    book.get_BookID(),
                    book.get_count(),
                    book.culculate().get_balance());
        }

        int id = InputUtil.readInt(
                scanner, "请输入要切换的账本编号：");

        manager.switchBook(id);
    }
}
