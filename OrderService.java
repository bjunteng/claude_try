public class OrderService {
    public void createOrder(String userId, String product) {
        // 跨文件调用漏洞方法（可能记录敏感信息）
        LoggerUtil.log(userId + " 购买了 " + product);
        // ...订单逻辑
    }
}