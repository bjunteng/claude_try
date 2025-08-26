import java.io.Serializable;

// 漏洞13: 可序列化类包含敏感字段
public class UserProfile implements Serializable {
    private String username;
    private String password; // 敏感信息应加密
    private String email;

    public UserProfile(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
    }

    // 漏洞14: toString()泄露敏感信息
    @Override
    public String toString() {
        return String.format("User[%s, %s, %s]", username, password, email);
    }
}