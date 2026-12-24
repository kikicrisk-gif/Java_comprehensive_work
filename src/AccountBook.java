import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class AccountBook {
    private final BigDecimal initialCapital;
    private final Map<Integer, Entry> entries = new LinkedHashMap<>();
    private final int BookID;
    private int nextid = 1;

    public AccountBook(int BookID, BigDecimal initialCapital) {
        if (BookID <= 0) {
            throw new IllegalArgumentException();
        }
        this.BookID = BookID;
        if (initialCapital == null || initialCapital.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException();
        }
        this.initialCapital = initialCapital;

    }

    public int get_BookID() {
        return BookID;
    }

    public List<Entry> get_Entries() {
        return List.copyOf(entries.values());
    }

    public Entry add_entry(String category, EntryType type, BigDecimal amount, String note) {
        int entryID = nextid;
        Entry i = new Entry(BookID, entryID, category, type, amount, note);
        Entry old = entries.putIfAbsent(entryID, i);
        if (old != null) {
            throw new IllegalArgumentException("账目编号重复");
        }
        nextid++;
        return i;
    }

    public int get_count() {
        return entries.size();
    }

    public AccountSunmmary culculate() {
        BigDecimal current_capital = initialCapital;
        BigDecimal total_income = BigDecimal.ZERO;
        BigDecimal total_expense = BigDecimal.ZERO;
        List<TransactionDetail> details = new ArrayList<>();

        for (Entry i : entries.values()) {
            current_capital = current_capital.add(i.getSignedAmount());
            TransactionDetail temp = new TransactionDetail(i, current_capital);
            details.add(temp);
            if (i.get_type() == EntryType.EXPENSE) {
                total_expense = total_expense.add(i.get_amount());
            } else
                total_income = total_income.add(i.getSignedAmount());

        }

        return new AccountSunmmary(total_income, total_expense, current_capital, details);

    }

    public void update_entry(int EntryID, Entry newEntry) {
        if (newEntry == null) {
            throw new IllegalArgumentException("新账目不能为空");
        }
        if (newEntry.get_EntryID() != EntryID || newEntry.get_BookID() != BookID) {
            throw new IllegalArgumentException("账目对象不存在或账本ID错误");
        }
        Entry old = entries.replace(EntryID, newEntry);
        if (old == null) {
            System.out.println("没有找到该账目");
            return;
        }
        System.out.println("修改对象为:" + old.toString());
        System.out.println("修改后：" + newEntry.toString());

    }

    public void printBook() {
        this.culculate().print_transaction_details();
    }

    public Entry search_entry(int EntryID) {
        return entries.get(EntryID);
    }

    public Entry delete_entry(int EntryID) {
        Entry i = entries.remove(EntryID);
        return i;
    }

    public List<Entry> searchByType(EntryType type) {
        if (type == null) {
            // System.out.println("请输入正确的类型");
            throw new IllegalArgumentException("请输入正确的类型");
        }
        List<Entry> result = new ArrayList<>();

        for (Entry i : entries.values()) {

            if (i.get_type() == type) {
                result.add(i);
            }
        }
        return List.copyOf(result);

    }

    public List<Entry> searchByCategory(String keyword) {
        List<Entry> result = new ArrayList<>();
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("禁止输入空的关键字");
        }
        keyword = keyword.trim();
        for (Entry i : entries.values()) {
            if (i.get_category().contains(keyword)) {
                result.add(i);
            }
        }
        return List.copyOf(result);
    }

    public List<Entry> searByAmount(BigDecimal low, BigDecimal high) {
        List<Entry> result = new ArrayList<>();
        if(low == null || high == null){
            throw new IllegalArgumentException("金额不能为空");
        }
        if(low.compareTo(high) > 0){
            throw new IllegalArgumentException("最低金额不能大于最大金额");
        }
        
        if(low.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException("输入金额不能为负数");
        }
        for(Entry i : entries.values()){
            if(i.get_amount().compareTo(low) >= 0 && i.get_amount().compareTo(high) <= 0){
                result.add (i);
            }
        }
        return  List.copyOf(result);
    }

    public List<Entry> searByTime(LocalDateTime beginning, LocalDateTime end) {
        if(beginning == null || end == null){
            throw new IllegalArgumentException("时间输入不合法");
        }
        if(beginning.isAfter(end)){
            throw new IllegalArgumentException("开始时间不能晚于结束时间");
        }
        List<Entry> result = new ArrayList<>();
        //LocalDateTime extensis_bigin = beginning.plusYears(-5).plusDays(-365).plusMinutes(-1);
        LocalDateTime extensis_end = end.plusMinutes(1);
        for(Entry i : entries.values()){
            if(!beginning.isBefore(i.getCreateTime()) && extensis_end.isAfter(i.getCreateTime())){
                result.add (i);
            }
        }
        return List.copyOf(result);
    }
}
