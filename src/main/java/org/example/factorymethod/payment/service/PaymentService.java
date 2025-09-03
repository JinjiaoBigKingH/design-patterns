package org.example.factorymethod.payment.service;

import org.example.factorymethod.payment.PaymentInfo;
import org.example.factorymethod.payment.PaymentResult;
import org.example.factorymethod.payment.factory.PaymentFactory;
import org.example.factorymethod.payment.factory.impl.AlipayPaymentFactory;
import org.example.factorymethod.payment.factory.impl.BankCardPaymentFactory;
import org.example.factorymethod.payment.factory.impl.WeChatPaymentFactory;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 支付服务类 - 实际项目中的业务层
 * 这个类展示了工厂方法模式在支付系统中的实际应用
 * 通常在Spring项目中会标注@Service注解
 */
public class PaymentService {
    
    // 工厂注册表 - 在实际项目中可能通过Spring容器管理
    private final Map<String, PaymentFactory> paymentFactories;
    
    // 订单号生成器
    private final AtomicLong orderIdGenerator = new AtomicLong(1000000);
    
    public PaymentService() {
        paymentFactories = new HashMap<>();
        registerPaymentFactory(new AlipayPaymentFactory());
        registerPaymentFactory(new WeChatPaymentFactory());
        registerPaymentFactory(new BankCardPaymentFactory());
    }
    
    /**
     * 注册支付工厂
     * 在实际项目中，这可能通过依赖注入或配置文件实现
     * 
     * @param factory 支付工厂
     */
    private void registerPaymentFactory(PaymentFactory factory) {
        paymentFactories.put(factory.getSupportedPaymentType(), factory);
    }
    
    /**
     * 处理支付 - 主要业务方法
     * 根据支付方式选择合适的工厂创建支付实例并处理支付
     * 
     * @param paymentType 支付方式
     * @param orderId 订单ID
     * @param amount 支付金额
     * @param paymentInfo 支付信息
     * @return 支付结果
     */
    public PaymentResult processPayment(String paymentType, String orderId, 
                                      BigDecimal amount, PaymentInfo paymentInfo) {
        if (paymentType == null || paymentType.trim().isEmpty()) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.FAILED,
                "支付方式不能为空",
                "SERVICE_001"
            );
        }
        
        PaymentFactory factory = paymentFactories.get(paymentType.toUpperCase());
        if (factory == null) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.FAILED,
                "不支持的支付方式: " + paymentType,
                "SERVICE_002"
            );
        }
        
        return factory.processPayment(orderId, amount, paymentInfo);
    }
    
    /**
     * 创建订单并支付 - 完整的业务流程
     * 
     * @param paymentType 支付方式
     * @param amount 支付金额
     * @param paymentInfo 支付信息
     * @param productName 商品名称
     * @return 支付结果
     */
    public PaymentResult createOrderAndPay(String paymentType, BigDecimal amount, 
                                         PaymentInfo paymentInfo, String productName) {
        // 1. 生成订单号
        String orderId = generateOrderId();
        
        // 2. 创建订单（在实际项目中会保存到数据库）
        System.out.println("创建订单成功 - 订单号: " + orderId + ", 商品: " + productName);
        
        // 3. 处理支付
        return processPayment(paymentType, orderId, amount, paymentInfo);
    }
    
    /**
     * 批量支付处理
     * 实际项目中的批量支付场景，如商家批量提现
     * 
     * @param payments 支付信息数组
     * @return 成功支付的数量
     */
    public BatchPaymentResult batchPayment(PaymentRequest[] payments) {
        if (payments == null || payments.length == 0) {
            return new BatchPaymentResult(0, 0, "批量支付列表为空");
        }
        
        int successCount = 0;
        int totalCount = payments.length;
        StringBuilder errorMessages = new StringBuilder();
        
        for (int i = 0; i < payments.length; i++) {
            PaymentRequest request = payments[i];
            try {
                PaymentResult result = processPayment(
                    request.getPaymentType(), 
                    request.getOrderId(), 
                    request.getAmount(), 
                    request.getPaymentInfo()
                );
                
                if (result.isSuccess()) {
                    successCount++;
                } else {
                    errorMessages.append("订单").append(request.getOrderId())
                               .append("支付失败: ").append(result.getMessage()).append("; ");
                }
            } catch (Exception e) {
                errorMessages.append("订单").append(request.getOrderId())
                           .append("处理异常: ").append(e.getMessage()).append("; ");
            }
        }
        
        return new BatchPaymentResult(successCount, totalCount, errorMessages.toString());
    }
    
    /**
     * 获取支付方式信息
     * 
     * @param paymentType 支付方式
     * @return 支付方式详细信息
     */
    public PaymentMethodInfo getPaymentMethodInfo(String paymentType) {
        PaymentFactory factory = paymentFactories.get(paymentType.toUpperCase());
        if (factory == null) {
            return null;
        }
        
        return new PaymentMethodInfo(
            factory.getSupportedPaymentType(),
            factory.getFeeRate(),
            factory.getPaymentLimit(),
            factory.requiresPassword()
        );
    }
    
    /**
     * 获取所有支持的支付方式
     * @return 支付方式数组
     */
    public String[] getSupportedPaymentTypes() {
        return paymentFactories.keySet().toArray(new String[0]);
    }
    
    /**
     * 生成订单号
     */
    private String generateOrderId() {
        return "ORDER_" + System.currentTimeMillis() + "_" + orderIdGenerator.incrementAndGet();
    }
    
    /**
     * 支付请求实体类
     */
    public static class PaymentRequest {
        private String paymentType;
        private String orderId;
        private BigDecimal amount;
        private PaymentInfo paymentInfo;
        
        public PaymentRequest(String paymentType, String orderId, BigDecimal amount, PaymentInfo paymentInfo) {
            this.paymentType = paymentType;
            this.orderId = orderId;
            this.amount = amount;
            this.paymentInfo = paymentInfo;
        }
        
        // Getters
        public String getPaymentType() { return paymentType; }
        public String getOrderId() { return orderId; }
        public BigDecimal getAmount() { return amount; }
        public PaymentInfo getPaymentInfo() { return paymentInfo; }
    }
    
    /**
     * 批量支付结果
     */
    public static class BatchPaymentResult {
        private int successCount;
        private int totalCount;
        private String errorMessage;
        
        public BatchPaymentResult(int successCount, int totalCount, String errorMessage) {
            this.successCount = successCount;
            this.totalCount = totalCount;
            this.errorMessage = errorMessage;
        }
        
        public int getSuccessCount() { return successCount; }
        public int getTotalCount() { return totalCount; }
        public int getFailedCount() { return totalCount - successCount; }
        public String getErrorMessage() { return errorMessage; }
        public boolean isAllSuccess() { return successCount == totalCount; }
    }
    
    /**
     * 支付方式信息
     */
    public static class PaymentMethodInfo {
        private String type;
        private BigDecimal feeRate;
        private BigDecimal paymentLimit;
        private boolean requiresPassword;
        
        public PaymentMethodInfo(String type, BigDecimal feeRate, BigDecimal paymentLimit, boolean requiresPassword) {
            this.type = type;
            this.feeRate = feeRate;
            this.paymentLimit = paymentLimit;
            this.requiresPassword = requiresPassword;
        }
        
        public String getType() { return type; }
        public BigDecimal getFeeRate() { return feeRate; }
        public BigDecimal getPaymentLimit() { return paymentLimit; }
        public boolean isRequiresPassword() { return requiresPassword; }
    }
}