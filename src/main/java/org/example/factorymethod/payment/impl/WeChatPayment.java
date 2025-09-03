package org.example.factorymethod.payment.impl;

import org.example.factorymethod.payment.PaymentInfo;
import org.example.factorymethod.payment.PaymentMethod;
import org.example.factorymethod.payment.PaymentResult;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 微信支付实现
 * 模拟微信支付的实际业务逻辑
 */
public class WeChatPayment implements PaymentMethod {
    
    private static final Pattern WECHAT_ACCOUNT_PATTERN = 
        Pattern.compile("^(1[3-9]\\d{9}|[a-zA-Z][a-zA-Z0-9_-]{5,19})$");
    
    private static final BigDecimal FEE_RATE = new BigDecimal("0.006"); // 0.6%手续费
    private static final BigDecimal PAYMENT_LIMIT = new BigDecimal("20000"); // 2万限额
    
    @Override
    public PaymentResult pay(String orderId, BigDecimal amount, PaymentInfo paymentInfo) {
        System.out.println("=== 微信支付处理 ===");
        
        // 1. 验证支付信息
        if (!validatePaymentInfo(paymentInfo)) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.INVALID_ACCOUNT,
                "微信账号格式无效",
                "WECHAT_001"
            );
        }
        
        // 2. 检查支付限额
        if (amount.compareTo(PAYMENT_LIMIT) > 0) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.LIMIT_EXCEEDED,
                "超出微信支付单笔支付限额：" + PAYMENT_LIMIT,
                "WECHAT_002"
            );
        }
        
        // 3. 模拟指纹/面容验证（微信支付特色）
        if (paymentInfo.getDeviceId() == null) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.FAILED,
                "需要设备验证",
                "WECHAT_003"
            );
        }
        
        // 4. 模拟余额检查
        if (amount.compareTo(new BigDecimal("15000")) > 0) {
            // 模拟大额支付需要实名认证
            if (paymentInfo.getRealName() == null || paymentInfo.getIdCard() == null) {
                return PaymentResult.failure(
                    PaymentResult.PaymentStatus.RISK_CONTROL,
                    "大额支付需要实名认证",
                    "WECHAT_004"
                );
            }
        }
        
        // 5. 计算手续费
        BigDecimal fee = amount.multiply(FEE_RATE);
        
        // 6. 模拟支付处理
        try {
            Thread.sleep(800); // 模拟网络延迟
            
            // 生成交易流水号
            String transactionId = "WECHAT_" + System.currentTimeMillis() + "_" + 
                                 UUID.randomUUID().toString().substring(0, 8);
            
            System.out.println("微信账号: " + paymentInfo.getAccount());
            System.out.println("订单号: " + orderId);
            System.out.println("支付金额: ¥" + amount);
            System.out.println("手续费: ¥" + fee);
            System.out.println("交易流水号: " + transactionId);
            System.out.println("微信支付成功！");
            
            return PaymentResult.success(transactionId, orderId, amount, fee, getPaymentType());
            
        } catch (InterruptedException e) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.TIMEOUT,
                "支付超时",
                "WECHAT_005"
            );
        }
    }
    
    @Override
    public boolean validatePaymentInfo(PaymentInfo paymentInfo) {
        return paymentInfo != null && 
               paymentInfo.getAccount() != null && 
               WECHAT_ACCOUNT_PATTERN.matcher(paymentInfo.getAccount()).matches();
    }
    
    @Override
    public String getPaymentType() {
        return "WECHAT";
    }
    
    @Override
    public BigDecimal getFeeRate() {
        return FEE_RATE;
    }
    
    @Override
    public boolean requiresPassword() {
        return false; // 微信支付通常使用指纹/面容/手势密码
    }
    
    @Override
    public BigDecimal getPaymentLimit() {
        return PAYMENT_LIMIT;
    }
}