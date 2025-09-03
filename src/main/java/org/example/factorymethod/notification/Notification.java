package org.example.factorymethod.notification;

/**
 * 通知接口 - 定义通知的统一行为
 * 在实际项目中，这通常是所有通知类型的共同接口
 */
public interface Notification {
    
    /**
     * 发送通知
     * @param recipient 接收者
     * @param subject 主题
     * @param message 消息内容
     * @return 发送结果
     */
    boolean send(String recipient, String subject, String message);
    
    /**
     * 获取通知类型
     * @return 通知类型名称
     */
    String getType();
    
    /**
     * 验证接收者格式是否正确
     * @param recipient 接收者
     * @return 是否有效
     */
    boolean validateRecipient(String recipient);
}