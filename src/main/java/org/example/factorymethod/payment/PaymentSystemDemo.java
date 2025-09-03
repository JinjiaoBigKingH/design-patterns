package org.example.factorymethod;

import org.example.factorymethod.payment.PaymentInfo;
import org.example.factorymethod.payment.PaymentResult;
import org.example.factorymethod.payment.service.PaymentService;

import java.math.BigDecimal;

/**
 * 支付系统工厂方法模式演示类
 * 展示了在实际支付项目中如何使用工厂方法模式
 */
public class PaymentSystemDemo {
    
    public static void main(String[] args) {
        // 创建支付服务 - 在实际项目中通常通过依赖注入获取
        PaymentService paymentService = new PaymentService();
        
        System.out.println("=== 工厂方法模式演示 - 支付系统 ===\n");
        
        // 演示1: 支付宝支付
        demonstrateAlipayPayment(paymentService);
        
        // 演示2: 微信支付
        demonstrateWeChatPayment(paymentService);
        
        // 演示3: 银行卡支付
        demonstrateBankCardPayment(paymentService);
        
        // 演示4: 参数验证和错误处理
        demonstrateErrorHandling(paymentService);
        
        // 演示5: 批量支付
        demonstrateBatchPayment(paymentService);
        
        // 演示6: 支付方式信息查询
        demonstratePaymentMethodInfo(paymentService);
        
        System.out.println("=== 支付系统演示完成 ===");
        
        // 总结工厂方法模式在支付系统中的应用
        printPaymentSystemSummary();
    }
    
    /**
     * 演示支付宝支付
     */
    private static void demonstrateAlipayPayment(PaymentService paymentService) {
        System.out.println("【演示1: 支付宝支付】");
        
        PaymentInfo alipayInfo = new PaymentInfo("user@example.com", "123456");
        alipayInfo.setVerificationCode("888888"); // 大额支付需要验证码
        
        PaymentResult result = paymentService.createOrderAndPay(
            "ALIPAY",
            new BigDecimal("12888.88"),
            alipayInfo,
            "iPhone 15 Pro Max"
        );
        
        printPaymentResult(result);
        System.out.println();
    }
    
    /**
     * 演示微信支付
     */
    private static void demonstrateWeChatPayment(PaymentService paymentService) {
        System.out.println("【演示2: 微信支付】");
        
        PaymentInfo wechatInfo = new PaymentInfo("13812345678", "");
        wechatInfo.setDeviceId("DEVICE_12345");
        wechatInfo.setRealName("张三");
        wechatInfo.setIdCard("110101199001011234");
        
        PaymentResult result = paymentService.createOrderAndPay(
            "WECHAT",
            new BigDecimal("18888.00"),
            wechatInfo,
            "MacBook Pro M3"
        );
        
        printPaymentResult(result);
        System.out.println();
    }
    
    /**
     * 演示银行卡支付
     */
    private static void demonstrateBankCardPayment(PaymentService paymentService) {
        System.out.println("【演示3: 银行卡支付】");
        
        PaymentInfo bankInfo = new PaymentInfo("6217001234567890123", "123456");
        bankInfo.setRealName("李四");
        bankInfo.setIdCard("110101199002021234");
        bankInfo.setBankCode("ICBC");
        bankInfo.setVerificationCode("666666"); // 大额支付需要验证码
        
        PaymentResult result = paymentService.createOrderAndPay(
            "BANK_CARD",
            new BigDecimal("66666.66"),
            bankInfo,
            "特斯拉Model Y"
        );
        
        printPaymentResult(result);
        System.out.println();
    }
    
    /**
     * 演示错误处理
     */
    private static void demonstrateErrorHandling(PaymentService paymentService) {
        System.out.println("【演示4: 参数验证和错误处理】");
        
        // 4.1 不支持的支付方式
        System.out.println("4.1 不支持的支付方式:");
        PaymentInfo info = new PaymentInfo("test", "123456");
        PaymentResult result1 = paymentService.processPayment(
            "UNKNOWN", "ORDER_123", new BigDecimal("100"), info
        );
        printPaymentResult(result1);
        
        // 4.2 无效的支付金额
        System.out.println("4.2 无效的支付金额:");
        PaymentResult result2 = paymentService.processPayment(
            "ALIPAY", "ORDER_124", new BigDecimal("-100"), info
        );
        printPaymentResult(result2);
        
        // 4.3 支付宝账号格式错误
        System.out.println("4.3 支付宝账号格式错误:");
        PaymentInfo invalidAlipayInfo = new PaymentInfo("invalid-email", "123456");
        PaymentResult result3 = paymentService.processPayment(
            "ALIPAY", "ORDER_125", new BigDecimal("100"), invalidAlipayInfo
        );
        printPaymentResult(result3);
        
        // 4.4 超出支付限额
        System.out.println("4.4 超出支付限额:");
        PaymentInfo validInfo = new PaymentInfo("test@example.com", "123456");
        PaymentResult result4 = paymentService.processPayment(
            "ALIPAY", "ORDER_126", new BigDecimal("100000"), validInfo // 超出支付宝5万限额
        );
        printPaymentResult(result4);
        
        System.out.println();
    }
    
    /**
     * 演示批量支付
     */
    private static void demonstrateBatchPayment(PaymentService paymentService) {
        System.out.println("【演示5: 批量支付】");
        
        PaymentService.PaymentRequest[] requests = {
            new PaymentService.PaymentRequest(
                "ALIPAY", "BATCH_001", new BigDecimal("1000"), 
                new PaymentInfo("user1@example.com", "123456")
            ),
            new PaymentService.PaymentRequest(
                "WECHAT", "BATCH_002", new BigDecimal("2000"), 
                createWeChatPaymentInfo("13811111111")
            ),
            new PaymentService.PaymentRequest(
                "BANK_CARD", "BATCH_003", new BigDecimal("3000"), 
                createBankCardPaymentInfo("6217001111111111111")
            ),
            new PaymentService.PaymentRequest(
                "ALIPAY", "BATCH_004", new BigDecimal("100000"), // 这个会失败（超限额）
                new PaymentInfo("user2@example.com", "123456")
            )
        };
        
        PaymentService.BatchPaymentResult batchResult = paymentService.batchPayment(requests);
        
        System.out.println("批量支付结果:");
        System.out.println("总计: " + batchResult.getTotalCount() + " 笔");
        System.out.println("成功: " + batchResult.getSuccessCount() + " 笔");
        System.out.println("失败: " + batchResult.getFailedCount() + " 笔");
        if (!batchResult.getErrorMessage().isEmpty()) {
            System.out.println("失败原因: " + batchResult.getErrorMessage());
        }
        System.out.println();
    }
    
    /**
     * 演示支付方式信息查询
     */
    private static void demonstratePaymentMethodInfo(PaymentService paymentService) {
        System.out.println("【演示6: 支付方式信息查询】");
        
        String[] supportedTypes = paymentService.getSupportedPaymentTypes();
        System.out.println("支持的支付方式: ");
        
        for (String type : supportedTypes) {
            PaymentService.PaymentMethodInfo info = paymentService.getPaymentMethodInfo(type);
            System.out.println("- " + type + ":");
            System.out.println("  手续费率: " + info.getFeeRate().multiply(new BigDecimal("100")) + "%");
            System.out.println("  支付限额: ¥" + info.getPaymentLimit());
            System.out.println("  需要密码: " + (info.isRequiresPassword() ? "是" : "否"));
        }
        System.out.println();
    }
    
    /**
     * 打印支付结果
     */
    private static void printPaymentResult(PaymentResult result) {
        System.out.println("支付结果: " + result.getStatus().getDescription());
        if (result.isSuccess()) {
            System.out.println("交易流水号: " + result.getTransactionId());
            System.out.println("支付金额: ¥" + result.getAmount());
            System.out.println("手续费: ¥" + result.getFee());
        } else {
            System.out.println("错误信息: " + result.getMessage());
            if (result.getErrorCode() != null) {
                System.out.println("错误代码: " + result.getErrorCode());
            }
        }
    }
    
    /**
     * 创建微信支付信息
     */
    private static PaymentInfo createWeChatPaymentInfo(String phone) {
        PaymentInfo info = new PaymentInfo(phone, "");
        info.setDeviceId("DEVICE_" + System.currentTimeMillis());
        info.setRealName("张三");
        info.setIdCard("110101199001011234");
        return info;
    }
    
    /**
     * 创建银行卡支付信息
     */
    private static PaymentInfo createBankCardPaymentInfo(String cardNumber) {
        PaymentInfo info = new PaymentInfo(cardNumber, "123456");
        info.setRealName("李四");
        info.setIdCard("110101199002021234");
        info.setBankCode("ICBC");
        info.setVerificationCode("666666");
        return info;
    }
    
    /**
     * 打印支付系统工厂方法模式总结
     */
    private static void printPaymentSystemSummary() {
        System.out.println("\n=== 支付系统工厂方法模式总结 ===");
        System.out.println("1. 支付系统中的工厂方法模式优势:");
        System.out.println("   - 解耦支付方式的创建和使用");
        System.out.println("   - 易于添加新的支付方式（如数字货币、信用卡等）");
        System.out.println("   - 每个支付工厂职责单一，易于维护");
        System.out.println("   - 支持运行时动态选择支付方式");
        
        System.out.println("\n2. 实际生产环境应用场景:");
        System.out.println("   - 电商平台多种支付方式集成");
        System.out.println("   - 金融系统不同银行接口适配");
        System.out.println("   - 第三方支付聚合平台");
        System.out.println("   - 跨境支付多渠道处理");
        System.out.println("   - 企业级财务系统支付模块");
        
        System.out.println("\n3. 扩展性示例:");
        System.out.println("   - 新增Apple Pay: 创建ApplePayPayment和ApplePayPaymentFactory");
        System.out.println("   - 新增数字货币: 创建CryptocurrencyPayment和对应工厂");
        System.out.println("   - 新增分期付款: 创建InstallmentPayment和对应工厂");
        
        System.out.println("\n4. 与实际框架集成:");
        System.out.println("   - Spring Boot: 使用@Component自动注册工厂");
        System.out.println("   - 配置文件: 通过配置控制支付方式开关");
        System.out.println("   - 数据库: 支付配置和手续费率动态管理");
        System.out.println("   - 监控: 集成链路追踪和性能监控");
        
        System.out.println("\n5. 安全考虑:");
        System.out.println("   - 支付信息脱敏处理");
        System.out.println("   - 接口幂等性保证");
        System.out.println("   - 风控规则集成");
        System.out.println("   - 异常重试机制");
    }
}