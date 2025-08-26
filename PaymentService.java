public class PaymentService {
    public void processPayment(String cardNumber) {
        // 跨文件调用漏洞方法（泄露支付信息）
        LoggerUtil.log("支付卡号: " + cardNumber); // 严重敏感数据泄露
        // ...支付逻辑
    }
}