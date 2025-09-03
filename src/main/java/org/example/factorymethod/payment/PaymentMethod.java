package org.example.factorymethod.payment;

import java.math.BigDecimal;

/**
 * 支付方式接口 - 定义所有支付方式的统一行为
 * 在实际项目中，这是所有支付实现的核心接口
 */
public interface PaymentMethod {
    
    /**
     * 执行支付
     * @param orderId 订单ID
     * @param amount 支付金额
     * @param paymentInfo 支付信息（账号、密码等）
     * @return 支付结果
     */
    PaymentResult pay(String orderId, BigDecimal amount, PaymentInfo paymentInfo);
    
    /**
     * 验证支付信息
     * @param paymentInfo 支付信息
     * @return 验证结果
     */
    boolean validatePaymentInfo(PaymentInfo paymentInfo);
    
    /**
     * 获取支付方式名称
     * @return 支付方式名称
     */
    String getPaymentType();
    
    /**
     * 获取支付手续费率
     * @return 手续费率（百分比）
     */
    BigDecimal getFeeRate();
    
    /**
     * 支付是否需要密码验证
     * @return 是否需要密码
     */
    boolean requiresPassword();
    
    /**
     * 获取单笔支付限额
     * @return 单笔限额
     */
    BigDecimal getPaymentLimit();
}