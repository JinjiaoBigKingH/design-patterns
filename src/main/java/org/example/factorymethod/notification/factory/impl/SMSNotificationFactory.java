package org.example.factorymethod.notification.factory.impl;

import org.example.factorymethod.notification.Notification;
import org.example.factorymethod.notification.factory.NotificationFactory;
import org.example.factorymethod.notification.impl.SMSNotification;

/**
 * 短信通知工厂 - 具体工厂实现
 * 负责创建短信通知实例
 */
public class SMSNotificationFactory extends NotificationFactory {
    
    @Override
    public Notification createNotification() {
        return new SMSNotification();
    }
    
    @Override
    public String getSupportedType() {
        return "SMS";
    }
}