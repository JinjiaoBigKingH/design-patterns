package org.example.factorymethod.payment.impl;

import org.example.factorymethod.payment.PaymentInfo;
import org.example.factorymethod.payment.PaymentMethod;
import org.example.factorymethod.payment.PaymentResult;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 银行卡支付实现
 * 模拟银行卡支付的实际业务逻辑
 */
public class BankCardPayment implements PaymentMethod {
    
    private static final Pattern BANK_CARD_PATTERN = 
        Pattern.compile("^[0-9]{16,19}$");
    
    private static final BigDecimal FEE_RATE = new BigDecimal("0.003"); // 0.3%手续费
    private static final BigDecimal PAYMENT_LIMIT = new BigDecimal("100000"); // 10万限额
    
    @Override
    public PaymentResult pay(String orderId, BigDecimal amount, PaymentInfo paymentInfo) {
        System.out.println("=== 银行卡支付处理 ===");
        
        // 1. 验证支付信息
        if (!validatePaymentInfo(paymentInfo)) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.INVALID_ACCOUNT,
                "银行卡号格式无效",
                "BANK_001"
            );
        }
        
        // 2. 检查支付限额
        if (amount.compareTo(PAYMENT_LIMIT) > 0) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.LIMIT_EXCEEDED,
                "超出银行卡单笔支付限额：" + PAYMENT_LIMIT,
                "BANK_002"
            );
        }
        
        // 3. 验证银行卡密码
        if (paymentInfo.getPassword() == null || paymentInfo.getPassword().length() != 6) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.FAILED,
                "银行卡密码必须为6位数字",
                "BANK_003"
            );
        }
        
        // 4. 验证持卡人信息
        if (paymentInfo.getRealName() == null || paymentInfo.getIdCard() == null) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.FAILED,
                "银行卡支付需要持卡人姓名和身份证号",
                "BANK_004"
            );
        }
        
        // 5. 模拟银行风控
        if (amount.compareTo(new BigDecimal("50000")) > 0) {
            if (paymentInfo.getVerificationCode() == null) {
                return PaymentResult.failure(
                    PaymentResult.PaymentStatus.RISK_CONTROL,
                    "大额支付需要短信验证码",
                    "BANK_005"
                );
            }
        }
        
        // 6. 模拟银行系统验证
        String bankCode = paymentInfo.getBankCode();
        if (bankCode == null) {
            bankCode = determineBankCode(paymentInfo.getAccount());
        }
        
        // 7. 计算手续费
        BigDecimal fee = amount.multiply(FEE_RATE);
        
        // 8. 模拟银行支付处理
        try {
            Thread.sleep(2000); // 银行系统通常较慢
            
            // 生成交易流水号
            String transactionId = "BANK_" + bankCode + "_" + System.currentTimeMillis() + "_" + 
                                 UUID.randomUUID().toString().substring(0, 8);
            
            System.out.println("银行卡号: " + maskBankCard(paymentInfo.getAccount()));
            System.out.println("开户银行: " + getBankName(bankCode));
            System.out.println("持卡人: " + maskName(paymentInfo.getRealName()));
            System.out.println("订单号: " + orderId);
            System.out.println("支付金额: ¥" + amount);
            System.out.println("手续费: ¥" + fee);
            System.out.println("交易流水号: " + transactionId);
            System.out.println("银行卡支付成功！");
            
            return PaymentResult.success(transactionId, orderId, amount, fee, getPaymentType());
            
        } catch (InterruptedException e) {
            return PaymentResult.failure(
                PaymentResult.PaymentStatus.TIMEOUT,
                "银行系统响应超时",
                "BANK_006"
            );
        }
    }
    
    @Override
    public boolean validatePaymentInfo(PaymentInfo paymentInfo) {
        return paymentInfo != null && 
               paymentInfo.getAccount() != null && 
               BANK_CARD_PATTERN.matcher(paymentInfo.getAccount()).matches();
    }
    
    @Override
    public String getPaymentType() {
        return "BANK_CARD";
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
    
    /**
     * 根据卡号前缀确定银行代码
     */
    private String determineBankCode(String cardNumber) {
        if (cardNumber.startsWith("621700") || cardNumber.startsWith("622202")) {
            return "ICBC"; // 工商银行
        } else if (cardNumber.startsWith("622700") || cardNumber.startsWith("622208")) {
            return "CCB"; // 建设银行
        } else if (cardNumber.startsWith("622600") || cardNumber.startsWith("622601")) {
            return "ABC"; // 农业银行
        } else if (cardNumber.startsWith("622200") || cardNumber.startsWith("622201")) {
            return "BOC"; // 中国银行
        } else {
            return "OTHER"; // 其他银行
        }
    }
    
    /**
     * 获取银行名称
     */
    private String getBankName(String bankCode) {
        switch (bankCode) {
            case "ICBC": return "中国工商银行";
            case "CCB": return "中国建设银行";
            case "ABC": return "中国农业银行";
            case "BOC": return "中国银行";
            default: return "其他银行";
        }
    }
    
    /**
     * 银行卡号脱敏
     */
    private String maskBankCard(String cardNumber) {
        if (cardNumber.length() < 8) return cardNumber;
        return cardNumber.substring(0, 4) + "****" + "****" + cardNumber.substring(cardNumber.length() - 4);
    }
    
    /**
     * 姓名脱敏
     */
    private String maskName(String name) {
        if (name.length() < 2) return name;
        StringBuilder masked = new StringBuilder();
        masked.append(name.substring(0, 1));
        for (int i = 1; i < name.length(); i++) {
            masked.append("*");
        }
        return masked.toString();
    }
}