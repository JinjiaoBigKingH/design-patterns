package org.example.factorymethod.payment.impl;

import org.example.factorymethod.payment.PaymentInfo;
import org.example.factorymethod.payment.PaymentMethod;
import org.example.factorymethod.payment.PaymentResult;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 支付宝支付实现
 * 模拟支付宝支付的实际业务逻辑
 */
public class AlipayPayment implements PaymentMethod {
    
    private static final Pattern ALIPAY_ACCOUNT_PATTERN = 
        Pattern.compile("^(1[3-9]\\d{9}|[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
    
    private static final BigDecimal FEE_RATE = new BigDecimal("0.006"); // 0.6%手续费
    private static final BigDecimal PAYMENT_LIMIT = new BigDecimal("50000"); // 5万限额
    
    @Override
    public PaymentResult pay(String orderId, BigDecimal amount, PaymentInfo paymentInfo) {
        System.out.println("=== 支付宝支付处理 ===");
        
        // 1. 验证支付信息
        if (!validatePaymentInfo(paymentInfo)) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.INVALID_ACCOUNT, 
                "支付宝账号格式无效", 
                "ALIPAY_001"
            );
        }
        
        // 2. 检查支付限额
        if (amount.compareTo(PAYMENT_LIMIT) > 0) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.LIMIT_EXCEEDED,
                "超出支付宝单笔支付限额：" + PAYMENT_LIMIT,
                "ALIPAY_002"
            );
        }
        
        // 3. 模拟密码验证
        if (paymentInfo.getPassword() == null || paymentInfo.getPassword().length() < 6) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.FAILED,
                "支付密码不能少于6位",
                "ALIPAY_003"
            );
        }
        
        // 4. 模拟风控检查
        if (amount.compareTo(new BigDecimal("10000")) > 0 && paymentInfo.getVerificationCode() == null) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.RISK_CONTROL,
                "大额支付需要短信验证码",
                "ALIPAY_004"
            );
        }
        
        // 5. 计算手续费
        BigDecimal fee = amount.multiply(FEE_RATE);
        
        // 6. 模拟支付处理
        try {
            Thread.sleep(1000); // 模拟网络延迟
            
            // 生成交易流水号
            String transactionId = "ALIPAY_" + System.currentTimeMillis() + "_" + 
                                 UUID.randomUUID().toString().substring(0, 8);
            
            System.out.println("支付宝账号: " + paymentInfo.getAccount());
            System.out.println("订单号: " + orderId);
            System.out.println("支付金额: ¥" + amount);
            System.out.println("手续费: ¥" + fee);
            System.out.println("交易流水号: " + transactionId);
            System.out.println("支付宝支付成功！");
            
            return PaymentResult.success(transactionId, orderId, amount, fee, getPaymentType());
            
        } catch (InterruptedException e) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.TIMEOUT,
                "支付超时",
                "ALIPAY_005"
            );
        }
    }
    
    @Override
    public boolean validatePaymentInfo(PaymentInfo paymentInfo) {
        return paymentInfo != null && 
               paymentInfo.getAccount() != null && 
               ALIPAY_ACCOUNT_PATTERN.matcher(paymentInfo.getAccount()).matches();
    }
    
    @Override
    public String getPaymentType() {
        return "ALIPAY";
    }
    
    @Override
    public BigDecimal getFeeRate() {
        return FEE_RATE;
    }
    
    @Override
    public boolean requiresPassword() {
        return true;
    }
    
    @Override
    public BigDecimal getPaymentLimit() {
        return PAYMENT_LIMIT;
    }
}