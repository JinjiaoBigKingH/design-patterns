package org.example.factorymethod.notification.factory.impl;

import org.example.factorymethod.notification.Notification;
import org.example.factorymethod.notification.factory.NotificationFactory;
import org.example.factorymethod.notification.impl.WeChatNotification;

/**
 * 微信通知工厂 - 具体工厂实现
 * 负责创建微信通知实例
 */
public class WeChatNotificationFactory extends NotificationFactory {
    
    @Override
    public Notification createNotification() {
        return new WeChatNotification();
    }
    
    @Override
    public String getSupportedType() {
        return "WECHAT";
    }
}