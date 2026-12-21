import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;

public class AccountBook {
    private final BigDecimal initialCapital;
    private final Map<Integer, Entry> entries = new LinkedHashMap<>();
    private final int BookID;
    private  int nextid =1;

    public AccountBook(int BookID,BigDecimal initialCapital){
        if(BookID <= 0){
            throw new IllegalArgumentException();
        }
        this.BookID = BookID;
        if(initialCapital == null || initialCapital.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException();
        }
        this.initialCapital = initialCapital;
      
    }

    public int get_BookID(){
        return  BookID;
    }
    public List<Entry> get_Entries(){
        return List.copyOf(entries.values());
    }

    public Entry add_entry(String category, EntryType type, BigDecimal amount){
        int entryID = nextid;
        Entry i = new Entry(BookID, entryID, category, type, amount);
        Entry old = entries.putIfAbsent(entryID, i);
        if(old != null){
            throw new IllegalArgumentException("账目编号重复");
        }
        nextid++;
        return i;
    }

    public int get_count(){
        return  entries.size();
    }
    public AccountSunmmary culculate(){
        BigDecimal current_capital = initialCapital;
        BigDecimal total_income = BigDecimal.ZERO;
        BigDecimal total_expense = BigDecimal.ZERO;
        List<TransactionDetail> details = new ArrayList<>();

        for(Entry i : entries.values()){
            current_capital = current_capital.add(i.getSignedAmount());
            TransactionDetail temp = new TransactionDetail(i, current_capital);
            details.add(temp);
            if(i.get_type() == EntryType.EXPENSE){
            total_expense = total_expense.add(i.get_amount());
            }else
            total_income = total_income.add(i.getSignedAmount());
            
        }

        return new AccountSunmmary(total_income, total_expense, current_capital, details);
       
    }
    public void update_entry(int EntryID, Entry newEntry){
        if(newEntry == null){
            throw new IllegalArgumentException("新账目不能为空");
        }
        if(newEntry.get_EntryID() != EntryID || newEntry.get_BookID() != BookID){
            throw new IllegalArgumentException("账目对象不存在或账本ID错误");
        }
        Entry old = entries.replace(EntryID, newEntry);
        if(old == null){
            System.out.println("没有找到该账目");
            return ;
        }
        System.out.println("修改对象为:" + old.toString());
        System.out.println("修改后：" + newEntry.toString());
        
    }
    public void printBook(){
        this.culculate().print_transaction_details();
    }
    public Entry search_entry(int EntryID){
        return entries.get(EntryID);
    }
    public Entry delete_entry(int EntryID){
        Entry i = entries.remove(EntryID);
        if(i == null){
            System.out.println("被删除账目不存在");
        }
        return i;
    }


}
