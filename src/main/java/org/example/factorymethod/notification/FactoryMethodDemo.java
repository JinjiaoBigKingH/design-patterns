package org.example.factorymethod.notification;

import org.example.factorymethod.notification.service.NotificationService;

/**
 * 工厂方法模式演示类
 * 展示了在实际项目中如何使用工厂方法模式
 */
public class FactoryMethodDemo {
    
    public static void main(String[] args) {
        // 创建通知服务 - 在实际项目中通常通过依赖注入获取
        NotificationService notificationService = new NotificationService();
        
        System.out.println("=== 工厂方法模式演示 - 通知系统 ===\n");
        
        // 演示1: 发送邮件通知
        System.out.println("【演示1: 邮件通知】");
        boolean emailResult = notificationService.sendNotification(
            "EMAIL", 
            "user@example.com", 
            "系统通知", 
            "您的订单已发货，请注意查收！"
        );
        System.out.println("邮件发送结果: " + emailResult + "\n");
        
        // 演示2: 发送短信通知
        System.out.println("【演示2: 短信通知】");
        boolean smsResult = notificationService.sendNotification(
            "SMS", 
            "13812345678", 
            "验证码", 
            "您的验证码是: 123456，5分钟内有效。"
        );
        System.out.println("短信发送结果: " + smsResult + "\n");
        
        // 演示3: 发送微信通知
        System.out.println("【演示3: 微信通知】");
        boolean wechatResult = notificationService.sendNotification(
            "WECHAT", 
            "testUser123", 
            "活动通知", 
            "双11活动即将开始，快来抢购吧！"
        );
        System.out.println("微信发送结果: " + wechatResult + "\n");
        
        // 演示4: 不支持的通知类型
        System.out.println("【演示4: 不支持的通知类型】");
        boolean unknownResult = notificationService.sendNotification(
            "UNKNOWN", 
            "test", 
            "测试", 
            "这是一个测试消息"
        );
        System.out.println("未知类型发送结果: " + unknownResult + "\n");
        
        // 演示5: 参数验证
        System.out.println("【演示5: 参数验证】");
        boolean invalidEmailResult = notificationService.sendNotification(
            "EMAIL", 
            "invalid-email", 
            "测试", 
            "邮箱格式错误测试"
        );
        System.out.println("无效邮箱发送结果: " + invalidEmailResult + "\n");
        
        // 演示6: 批量发送
        System.out.println("【演示6: 批量发送】");
        String[] recipients = {"user1@example.com", "user2@example.com", "invalid-email"};
        int batchResult = notificationService.sendBatchNotification(
            "EMAIL", 
            recipients, 
            "批量通知", 
            "这是一条批量发送的通知消息"
        );
        System.out.println("批量发送成功数量: " + batchResult + "\n");
        
        // 演示7: 显示支持的通知类型
        System.out.println("【演示7: 支持的通知类型】");
        String[] supportedTypes = notificationService.getSupportedTypes();
        System.out.print("当前支持的通知类型: ");
        for (String type : supportedTypes) {
            System.out.print(type + " ");
        }
        System.out.println("\n");
        
        System.out.println("=== 工厂方法模式演示完成 ===");
        
        // 总结工厂方法模式的优势
        printPatternSummary();
    }
    
    /**
     * 打印工厂方法模式的优势和应用场景
     */
    private static void printPatternSummary() {
        System.out.println("\n=== 工厂方法模式总结 ===");
        System.out.println("1. 优势:");
        System.out.println("   - 解耦对象的创建和使用");
        System.out.println("   - 符合开闭原则，易于扩展新的通知类型");
        System.out.println("   - 每个工厂只负责创建一种产品，职责单一");
        System.out.println("   - 客户端不需要知道具体产品类的名称");
        
        System.out.println("\n2. 实际应用场景:");
        System.out.println("   - 数据库连接工厂（MySQL、Oracle、PostgreSQL）");
        System.out.println("   - 日志记录器工厂（文件日志、数据库日志、远程日志）");
        System.out.println("   - 支付方式工厂（支付宝、微信、银联）");
        System.out.println("   - 文件解析器工厂（Excel、CSV、JSON、XML）");
        System.out.println("   - 缓存实现工厂（Redis、Memcached、本地缓存）");
        
        System.out.println("\n3. 与简单工厂的区别:");
        System.out.println("   - 简单工厂: 一个工厂类创建所有产品");
        System.out.println("   - 工厂方法: 每个具体工厂创建一种产品");
        System.out.println("   - 工厂方法更符合单一职责原则和开闭原则");
    }
}