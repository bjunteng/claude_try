public class UserService {
    public void login(String username, String password) {
        // 跨文件调用漏洞方法（可能注入恶意日志）
        LoggerUtil.log("用户登录: " + username);
        // ...登录逻辑
    }
}