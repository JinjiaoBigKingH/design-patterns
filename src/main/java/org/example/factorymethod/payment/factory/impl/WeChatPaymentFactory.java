package org.example.factorymethod.payment.factory.impl;

import org.example.factorymethod.payment.PaymentMethod;
import org.example.factorymethod.payment.factory.PaymentFactory;
import org.example.factorymethod.payment.impl.WeChatPayment;

/**
 * 微信支付工厂 - 具体工厂实现
 * 负责创建微信支付实例
 */
public class WeChatPaymentFactory extends PaymentFactory {
    
    @Override
    public PaymentMethod createPaymentMethod() {
        return new WeChatPayment();
    }
    
    @Override
    public String getSupportedPaymentType() {
        return "WECHAT";
    }
}