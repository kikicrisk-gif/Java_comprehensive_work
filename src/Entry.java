import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.text.html.StyleSheet;
import java.time.*;
import java.time.format.DateTimeFormatter;

public final class Entry {
    private final int BookID;
    private final int EntryID;
    private final String category;
    private final EntryType type;
    private final BigDecimal amount;
    private final LocalDateTime createTime;
    private final String note;
    public static final int MAX_NOTE_LENGTH = 255;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public Entry(int BookID, int EntryID, String category, EntryType type, BigDecimal amount, String note) {
        this(BookID, EntryID, category, type, amount, note, LocalDateTime.now());
    }

    public Entry(int BookID, int EntryID, String category, EntryType type, BigDecimal amount,
            String note, LocalDateTime createTime) {
        this.BookID = BookID;
        this.EntryID = EntryID;
        this.category = category;
        this.type = type;
        this.amount = amount;
        this.createTime = createTime;
        this.note = note == null ? "" : note.strip();

        this.check_input();
    }

    public String getLocalDateTime(){
        String result = createTime.format(formatter);
        return result;
    }
    public LocalDateTime getCreateTime() {
        return createTime;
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

    public String get_note() {
        return note;
    }

    public String getDisplayNote() {
        return note.isEmpty() ? "无备注" : note;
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
        } else if (createTime == null) {
            throw new IllegalArgumentException("交易时间不能为空，请重试");
        } else if (note.codePointCount(0, note.length()) > MAX_NOTE_LENGTH) {
            throw new IllegalArgumentException("备注不能超过" + MAX_NOTE_LENGTH + "个字符");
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
        return new Entry(BookID, EntryID, category, type, new_value, note, createTime);
    }

    public Entry Withcategory(String new_value) {
        return new Entry(BookID, EntryID, new_value, type, amount, note, createTime);
    }

    public Entry Withtype(EntryType new_value) {
        return new Entry(BookID, EntryID, category, new_value, amount, note, createTime);
    }

    public Entry Withnote(String newNote) {
        return new Entry(BookID, EntryID, category, type, amount, newNote, createTime);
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
                "账本ID=%d | 账目ID=%d | 创建时间=%s | 类型=%s | 金额=%.2f | 类别=%s | 备注=%s",
                BookID, EntryID, getLocalDateTime(), type, amount, category, getDisplayNote());
    }
}
