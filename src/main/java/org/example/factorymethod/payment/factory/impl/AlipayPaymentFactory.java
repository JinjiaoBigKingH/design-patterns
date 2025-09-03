package org.example.factorymethod.payment.factory.impl;

import org.example.factorymethod.payment.PaymentMethod;
import org.example.factorymethod.payment.factory.PaymentFactory;
import org.example.factorymethod.payment.impl.AlipayPayment;

/**
 * 支付宝支付工厂 - 具体工厂实现
 * 负责创建支付宝支付实例
 */
public class AlipayPaymentFactory extends PaymentFactory {
    
    @Override
    public PaymentMethod createPaymentMethod() {
        return new AlipayPayment();
    }
    
    @Override
    public String getSupportedPaymentType() {
        return "ALIPAY";
    }
}