package org.example.factorymethod.payment.factory;

import org.example.factorymethod.payment.PaymentMethod;
import org.example.factorymethod.payment.PaymentInfo;
import org.example.factorymethod.payment.PaymentResult;

import java.math.BigDecimal;

/**
 * 支付方式工厂抽象类 - 工厂方法模式的核心
 * 定义了创建支付方式对象的抽象方法和通用的支付流程
 */
public abstract class PaymentFactory {
    
    /**
     * 工厂方法 - 由子类实现具体的创建逻辑
     * @return 具体的支付方式实现
     */
    public abstract PaymentMethod createPaymentMethod();
    
    /**
     * 模板方法 - 定义了完整的支付流程
     * 这个方法展示了工厂方法模式在支付系统中的典型应用
     * 
     * @param orderId 订单ID
     * @param amount 支付金额
     * @param paymentInfo 支付信息
     * @return 支付结果
     */
    public PaymentResult processPayment(String orderId, BigDecimal amount, PaymentInfo paymentInfo) {
        // 1. 参数验证
        if (orderId == null || orderId.trim().isEmpty()) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.FAILED,
                "订单ID不能为空",
                "COMMON_001"
            );
        }
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.FAILED,
                "支付金额必须大于0",
                "COMMON_002"
            );
        }
        
        if (paymentInfo == null) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.FAILED,
                "支付信息不能为空",
                "COMMON_003"
            );
        }
        
        try {
            // 2. 使用工厂方法创建具体的支付方式实例
            PaymentMethod paymentMethod = createPaymentMethod();
            
            // 3. 记录支付开始日志
            System.out.println("开始处理支付 - 支付方式: " + paymentMethod.getPaymentType());
            System.out.println("订单ID: " + orderId + ", 金额: ¥" + amount);
            
            // 4. 检查支付限额
            if (amount.compareTo(paymentMethod.getPaymentLimit()) > 0) {
                return PaymentResult.failure(
                    PaymentResult.PaymentStatus.LIMIT_EXCEEDED,
                    "超出" + paymentMethod.getPaymentType() + "支付限额",
                    "LIMIT_001"
                );
            }
            
            // 5. 执行具体的支付逻辑
            PaymentResult result = paymentMethod.pay(orderId, amount, paymentInfo);
            
            // 6. 记录支付结果日志
            if (result.isSuccess()) {
                System.out.println("支付处理成功 - 方式: " + paymentMethod.getPaymentType() + 
                                 ", 流水号: " + result.getTransactionId());
            } else {
                System.err.println("支付处理失败 - 方式: " + paymentMethod.getPaymentType() + 
                                 ", 原因: " + result.getMessage());
            }
            
            return result;
            
        } catch (Exception e) {
            System.err.println("支付处理异常: " + e.getMessage());
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.FAILED,
                "系统异常: " + e.getMessage(),
                "SYSTEM_001"
            );
        }
    }
    
    /**
     * 获取工厂支持的支付方式类型
     * @return 支付方式类型
     */
    public abstract String getSupportedPaymentType();
    
    /**
     * 获取支付方式的手续费率
     * @return 手续费率
     */
    public BigDecimal getFeeRate() {
        return createPaymentMethod().getFeeRate();
    }
    
    /**
     * 获取支付限额
     * @return 支付限额
     */
    public BigDecimal getPaymentLimit() {
        return createPaymentMethod().getPaymentLimit();
    }
    
    /**
     * 检查是否需要密码验证
     * @return 是否需要密码
     */
    public boolean requiresPassword() {
        return createPaymentMethod().requiresPassword();
    }
}