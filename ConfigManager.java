import java.util.Properties;
import java.io.FileInputStream;

// 漏洞15: 不安全的配置文件读取（跨文件配置风险）
public class ConfigManager {
    public static Properties loadConfig(String file) {
        Properties props = new Properties();
        try {
            props.load(new FileInputStream(file)); // 未校验文件路径
            // 跨文件共享配置可能泄露敏感信息
            UserManagement.DB_URL = props.getProperty("db.url");
        } catch (IOException e) {
            e.printStackTrace();
        }
        return props;
    }
}