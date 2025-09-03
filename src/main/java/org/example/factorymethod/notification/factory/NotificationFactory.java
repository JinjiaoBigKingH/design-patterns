package org.example.factorymethod.notification.factory;

import org.example.factorymethod.notification.Notification;

/**
 * 通知工厂抽象类 - 工厂方法模式的核心
 * 定义了创建通知对象的抽象方法，让子类决定具体创建哪种通知
 */
public abstract class NotificationFactory {
    
    /**
     * 工厂方法 - 由子类实现具体的创建逻辑
     * @return 具体的通知实现
     */
    public abstract Notification createNotification();
    
    /**
     * 模板方法 - 定义了发送通知的完整流程
     * 这个方法展示了工厂方法模式的典型应用场景
     * 
     * @param recipient 接收者
     * @param subject 主题
     * @param message 消息内容
     * @return 发送结果
     */
    public boolean sendNotification(String recipient, String subject, String message) {
        // 验证参数
        if (recipient == null || recipient.trim().isEmpty()) {
            System.err.println("接收者不能为空");
            return false;
        }
        
        if (message == null || message.trim().isEmpty()) {
            System.err.println("消息内容不能为空");
            return false;
        }
        
        try {
            // 使用工厂方法创建具体的通知实例
            Notification notification = createNotification();
            
            // 记录日志
            System.out.println("准备发送" + notification.getType() + "通知...");
            
            // 发送通知
            boolean result = notification.send(recipient, subject, message);
            
            if (result) {
                System.out.println("通知发送成功 - 类型: " + notification.getType());
            } else {
                System.err.println("通知发送失败 - 类型: " + notification.getType());
            }
            
            return result;
            
        } catch (Exception e) {
            System.err.println("发送通知时出现异常: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 获取工厂支持的通知类型
     * @return 通知类型
     */
    public abstract String getSupportedType();
}