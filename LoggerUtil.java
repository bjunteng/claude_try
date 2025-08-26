import java.io.FileWriter;
import java.io.IOException;

// 漏洞16: 跨文件日志注入
public class LoggerUtil {
    // 漏洞方法：未过滤用户输入的日志记录
    public static void log(String message) {
        try (FileWriter fw = new FileWriter("app.log", true)) {
            fw.write(message + "\n"); // 直接写入未过滤内容
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}