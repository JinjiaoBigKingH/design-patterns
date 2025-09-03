package org.example.factorymethod.payment.factory.impl;

import org.example.factorymethod.payment.PaymentMethod;
import org.example.factorymethod.payment.factory.PaymentFactory;
import org.example.factorymethod.payment.impl.BankCardPayment;

/**
 * 银行卡支付工厂 - 具体工厂实现
 * 负责创建银行卡支付实例
 */
public class BankCardPaymentFactory extends PaymentFactory {
    
    @Override
    public PaymentMethod createPaymentMethod() {
        return new BankCardPayment();
    }
    
    @Override
    public String getSupportedPaymentType() {
        return "BANK_CARD";
    }
}