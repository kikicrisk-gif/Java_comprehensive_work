import java.util.Scanner;

public class ConsoleUI {
    private final Scanner scanner;
    private final AccountBookManager manager;
    private final static String []choice ={"添加账目","查询账目","修改账目","删除账目","查看流水","查看统计","创建账本","切换账本","退出系统"};
    public ConsoleUI(Scanner scanner, AccountBookManager manager) {
        this.scanner = scanner;
        this.manager = manager;
    }

    private void showMenu() {
        System.out.println("=".repeat(60));
        System.out.printf("%15s%n", "个人记账管理系统");
        System.out.println("=".repeat(60));
        for(int i=0; i < choice.length;i++){
            System.out.println(i+"." + choice[i]);
        }

    }
    

    public void start() {
        showMenu();
    }

    private void searchEntry() {
    }

    private void updateEntry() {
    }

    private void deleteEntry() {
    }

    private void showDetails() {
    }

    private void showSummary() {
    }

    private void switchBook() {
    }
}
