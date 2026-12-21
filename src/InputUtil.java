import java.math.BigDecimal;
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

    public static EntryType readEntryType(Scanner scanner, String prompt) {
        
        while (true) {
            System.out.printf("%10s | %15s%n",prompt,"（请输入填收入支出或EXPENSE INCOME）");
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
}
