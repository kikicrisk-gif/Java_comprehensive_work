import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

public class InputUtil {
    public static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.println(prompt);
            String input = scanner.nextLine().trim();

            try {
                int output = Integer.parseInt(input);
                return output;
            } catch (NumberFormatException e) {
                System.out.println("输入错误，请输入正确的整数");
            }
        }
    }

    public static BigDecimal readBigDecimal(Scanner scanner, String prompt) {
        while (true) {
            System.out.println(prompt);
            String input = scanner.nextLine().trim();
            try {
                BigDecimal output = new BigDecimal(input);
                return output;
            } catch (NumberFormatException e) {
                System.out.println("输入错误，请输入正确的金额");// TODO: handle exception
            }
        }
    }

    public static String readString(Scanner scanner, String promopt) {
        while (true) {
            System.out.println(promopt);
            String input = scanner.nextLine().trim();
            if (input.isBlank()) {
                System.out.println("禁止输入空字符串");
                continue;
            }
            return input;
            
        }
    }

    public static String readNote(Scanner scanner, boolean allowEmpty) {
        while (true) {
            System.out.println(allowEmpty ? "请输入备注（回车跳过）：" : "请输入新备注：");
            String note = scanner.nextLine().strip();
            if (!allowEmpty && note.isEmpty()) {
                System.out.println("重写时请输入备注内容");
            } else if (note.codePointCount(0, note.length()) > Entry.MAX_NOTE_LENGTH) {
                System.out.println("备注不能超过" + Entry.MAX_NOTE_LENGTH + "个字符，请重新输入");
            } else {
                return note;
            }
        }
    }

    public static EntryType readEntryType(Scanner scanner, String prompt) {
        
        while (true) {
            System.out.printf("%10s  %15s%n",prompt,"（请输入填收入支出或EXPENSE INCOME）");
            String input = scanner.nextLine().trim();
                    
                if (input.equalsIgnoreCase("EXPENSE") || input.equalsIgnoreCase("支出")) {
                    return EntryType.EXPENSE;
                } else if (input.equalsIgnoreCase("INCOME") || input.equalsIgnoreCase("收入")) {
                    return EntryType.INCOME;
                }else{
                    System.out.println("请输入正确类型");
                }
        }
    }
    
    public static LocalDateTime readDateTime( Scanner scanner, String prompt){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm").withResolverStyle(ResolverStyle.STRICT);
        while(true){
            System.out.println(prompt);
            try{
                String input = scanner.nextLine().trim();
                LocalDateTime time = LocalDateTime.parse(input, formatter);
                return time;
            }catch(DateTimeParseException e){
                System.out.println("输入时间不合法，请重新输入");
            }
        }
    }
}
