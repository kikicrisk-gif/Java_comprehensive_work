import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;

public class AccountBookManager {
    private final Map<Integer, AccountBook> books_map = new LinkedHashMap<>();
    private int nextbookid = 1;
    private AccountBook currentBook;

    public AccountBook get_cuurentBook() {
        return currentBook;
    }

    public List<AccountBook> get_Books(){
        return List.copyOf(books_map.values());
    }
    public AccountBook requireAccountBook(){
        if(currentBook == null){
            throw new IllegalStateException("当前可用账本为空，请先创建账本");
        }
        return currentBook;
    }
    public AccountBook create_AccountBook(BigDecimal init_capital) {
        AccountBook i = new AccountBook(nextbookid, init_capital);
        AccountBook old = books_map.putIfAbsent(nextbookid, i);
        if (old != null) {
            throw new IllegalArgumentException("账本编号重复");
        }
        nextbookid++;
        if (currentBook == null) {
            currentBook = i;
        }
        return i;
    }

    public void switchBook(int BookID) {
        if ( ! books_map.containsKey(BookID)) {
            throw new IllegalArgumentException("切换的账本编号不存在");
        }
        AccountBook i = books_map.get(BookID);
        currentBook = i;
        System.out.println("当前控制账本为：" + BookID);
    }
}
