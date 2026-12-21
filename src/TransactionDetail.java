import java.math.BigDecimal;
public class TransactionDetail {
    private final Entry entry;
    private final BigDecimal balanceAfter;

    public TransactionDetail(Entry i, BigDecimal balanceAfter){
        this.entry = i;
        this.balanceAfter = balanceAfter;
    }
    public Entry get_Entry(){
        return entry;
    }
    public BigDecimal get_balanceAfter(){
        return balanceAfter;
    }
}
