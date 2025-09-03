package org.example.factorymethod.notification.factory.impl;

import org.example.factorymethod.notification.Notification;
import org.example.factorymethod.notification.factory.NotificationFactory;
import org.example.factorymethod.notification.impl.EmailNotification;

/**
 * 邮件通知工厂 - 具体工厂实现
 * 负责创建邮件通知实例
 */
public class EmailNotificationFactory extends NotificationFactory {
    
    @Override
    public Notification createNotification() {
        return new EmailNotification();
    }
    
    @Override
    public String getSupportedType() {
        return "EMAIL";
    }
}