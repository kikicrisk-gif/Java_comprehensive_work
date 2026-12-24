import java.math.BigDecimal;
import java.util.List;

public class AccountSunmmary {
    private final BigDecimal total_income;
    private final BigDecimal total_expense;
    private final BigDecimal balance;
    private final List<TransactionDetail> details;

    public AccountSunmmary(BigDecimal income, BigDecimal expense, BigDecimal balance, List<TransactionDetail> list) {
        this.total_income = income;
        this.total_expense = expense;
        this.balance = balance;
        this.details = List.copyOf(list);
    }

    public BigDecimal get_total_income() {
        return total_income;
    }

    public BigDecimal get_total_expense() {
        return total_expense;
    }

    public BigDecimal get_balance() {
        return balance;
    }

    public List<TransactionDetail> get_Details() {
        return details;
    }

    public void print_transaction_details() {
        //this.culculate();
        System.out.println("=".repeat(66));
        System.out.println("个人交易流水");
        System.out.println("=".repeat(66));
        System.out.printf("%6s | %6s | %6s | %s | %s%n",
                "交易类型", "交易金额", "交易余额", "交易类别", "备注");
        System.out.println("-".repeat(66));
        List<TransactionDetail> list = get_Details();
        for (TransactionDetail i : list) {
            Entry entry = i.get_Entry();
            System.out.printf(
                    "%10s | %+10.2f | %10.2f | %s | %s%n",
                    entry.get_type(),
                    entry.getSignedAmount(),
                    i.get_balanceAfter(),
                    entry.get_category(), entry.getDisplayNote());
        }
        System.out.println("=".repeat(66));
        System.out.printf("总收入：%,12.2f%n", get_total_income());
        System.out.printf("总支出：%,12.2f%n", get_total_expense());
        System.out.printf("当前余额：%,12.2f%n", get_balance());
        System.out.println("=".repeat(66));
    }
}
