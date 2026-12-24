import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class CsvExporter {

    // 1. 处理CSV中的特殊字符
    private static String escape(String value) {

        if (value.contains(",")
                || value.contains("\"")
                || value.contains("\n")
                || value.contains("\r")) {

            String result = value.replace("\"", "\"\"");
            return "\"" + result + "\"";
        }

        return value;
    }

    // 2. 将账目集合转换成CSV格式
    public static void write(List<Entry> entries, Writer out)
            throws IOException {

        // 写入表头
        out.write("账本编号,账目编号,类别,收支类型,金额\r\n");

        // 遍历账目集合
        for (Entry entry : entries) {

            // 获取账目信息并拼接成CSV格式
            out.write(entry.get_BookID() + ","
                    + entry.get_EntryID() + ","
                    + escape(entry.get_category()) + ","
                    + entry.get_type().name() + ","
                    + entry.get_amount().toPlainString() + "\r\n");
        }
    }

    // 3. 将CSV数据写入本地文件
    public static void export(List<Entry> entries, Path file)
            throws IOException {

        // 使用UTF-8编码，自动关闭文件输出流
        try (Writer out = Files.newBufferedWriter(
                file,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW)) {

            write(entries, out);
        }
    }
}