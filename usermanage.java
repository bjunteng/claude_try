import java.sql.*;
import java.util.Base64;
import java.util.Scanner;

public class UserManagement {
    // 漏洞1: 硬编码数据库凭证
    private static final String DB_URL = "jdbc:mysql://localhost:3306/userdb";
    private static final String DB_USER = "admin";
    private static final String DB_PASSWORD = "SecurePass123!"; // 硬编码敏感信息

    // 漏洞2: 不安全的加密密钥存储
    private static final String ENCRYPTION_KEY = "mysecretkey"; // 密钥强度不足且硬编码

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("请输入用户名: ");
        String username = scanner.nextLine();

        System.out.print("请输入密码: ");
        String password = scanner.nextLine();

        // 漏洞3: 未验证输入直接使用
        if (authenticateUser(username, password)) {
            System.out.println("登录成功!");
            showUserInfo(username);
        } else {
            System.out.println("登录失败!");
        }

        scanner.close();
    }

    // 漏洞4: SQL注入风险 (直接拼接SQL语句)
    public static boolean authenticateUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = '" + username +
                "' AND password = '" + password + "'";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            return rs.next(); // 存在SQL注入风险
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 漏洞5: 敏感信息泄露 (在日志中打印密码)
    public static void createUser(String username, String password) {
        System.out.println("创建用户: " + username + ", 密码: " + password); // 日志泄露密码

        String sql = "INSERT INTO users (username, password) VALUES ('" + username + "', '" + password + "')";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 漏洞6: 不安全的密码存储 (明文存储)
    public static void updatePassword(String username, String newPassword) {
        String sql = "UPDATE users SET password = '" + newPassword + "' WHERE username = '" + username + "'";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 漏洞7: 不安全的加密实现 (使用Base64作为加密)
    public static String encryptData(String data) {
        // Base64是编码不是加密，容易被解码
        return Base64.getEncoder().encodeToString(data.getBytes());
    }

    // 漏洞8: 资源未正确关闭 (ResultSet未关闭)
    public static void showUserInfo(String username) {
        String sql = "SELECT * FROM users WHERE username = '" + username + "'";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            if (rs.next()) {
                System.out.println("用户ID: " + rs.getInt("id"));
                System.out.println("用户名: " + rs.getString("username"));
                System.out.println("邮箱: " + rs.getString("email"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            // 缺少对rs的关闭操作，可能导致资源泄露
            try { if (stmt != null) stmt.close(); } catch (SQLException e) { e.printStackTrace(); }
            try { if (conn != null) conn.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    // 漏洞9: 跨文件反序列化风险（可被恶意序列化数据利用）
    public static void loadUserData(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            UserProfile profile = (UserProfile) ois.readObject(); // 危险的反序列化
            System.out.println("加载用户数据: " + profile);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 漏洞10: 跨文件XXE注入风险
    public static void parseUserXML(String xmlFile) {
        try {
            String xmlContent = new String(Files.readAllBytes(Paths.get(xmlFile)));
            // 模拟XXE解析（实际中可能使用DocumentBuilder等）
            System.out.println("解析XML: " + xmlContent);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 漏洞11: 跨文件路径遍历
    public static void exportUserData(String username, String outputDir) {
        try {
            // 未校验路径合法性
            String exportPath = outputDir + "/" + username + "_export.txt";
            Files.write(Paths.get(exportPath), getUserInfo(username).getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 漏洞12: 跨文件共享不安全对象
    public static UserProfile getUserProfile(String username) {
        String sql = "SELECT * FROM users WHERE username = '" + username + "'";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                // 返回包含敏感信息的对象（可能被其他文件滥用）
                return new UserProfile(
                        rs.getString("username"),
                        rs.getString("password"), // 明文密码
                        rs.getString("email")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
