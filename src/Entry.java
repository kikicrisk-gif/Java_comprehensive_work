import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.text.html.StyleSheet;

public final class Entry {
    private final int BookID;
    private final int EntryID;
    private final String category;
    private final EntryType type;
    private final BigDecimal amount;

    public Entry(int BookID, int EntryID, String category, EntryType type, BigDecimal amount) {
        this.BookID = BookID;
        this.EntryID = EntryID;
        this.category = category;
        this.type = type;
        this.amount = amount;
        this.check_input();
    }

    public int get_BookID() {
        return BookID;
    }

    public int get_EntryID() {
        return EntryID;
    }

    public String get_category() {
        return category;
    }

    public EntryType get_type() {
        return type;
    }

    public BigDecimal get_amount() {
        return amount;
    }

    private void check_input() {
        if (BookID <= 0 || EntryID <= 0) {
            throw new IllegalArgumentException();
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException();
        } else if (type == null) {
            throw new IllegalArgumentException();
        } else if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException();
        }

    }

    public BigDecimal getSignedAmount() {
        if (get_type() == EntryType.EXPENSE) {
            return amount.negate();
        } else {
            return amount;
        }
    }

    public Entry Withamount(BigDecimal new_value) {
        return new Entry(BookID, EntryID, category, type, new_value);
    }

    public Entry Withcategory(String new_value) {
        return new Entry(BookID, EntryID, new_value, type, amount);
    }

    public Entry Withtype(EntryType new_value) {
        return new Entry(BookID, EntryID, category, new_value, amount);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Entry)) {
            return false;
        }
        Entry other = (Entry) obj;
        return other.BookID == this.BookID && other.EntryID == this.EntryID;
            
    }

    @Override
    public int hashCode() {
        return Objects.hash(BookID, EntryID);
    }

    @Override
    public String toString() {
        return String.format(
                "账本ID=%d | 账目ID=%d | 类型=%s | 金额=%.2f | 类别=%s",
                BookID, EntryID, type, amount, category);
    }
}
