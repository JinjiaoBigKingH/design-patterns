package org.example.factorymethod.notification.impl;

import org.example.factorymethod.notification.Notification;
import java.util.regex.Pattern;

/**
 * 邮件通知实现类
 * 模拟实际项目中的邮件发送功能
 */
public class EmailNotification implements Notification {
    
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
    
    @Override
    public boolean send(String recipient, String subject, String message) {
        if (!validateRecipient(recipient)) {
            System.err.println("邮件地址格式无效: " + recipient);
            return false;
        }
        
        // 模拟邮件发送逻辑
        System.out.println("=== 邮件通知 ===");
        System.out.println("收件人: " + recipient);
        System.out.println("主题: " + subject);
        System.out.println("内容: " + message);
        System.out.println("邮件发送成功！");
        System.out.println("===============");
        
        // 在实际项目中，这里会调用SMTP服务或第三方邮件API
        return true;
    }
    
    @Override
    public String getType() {
        return "EMAIL";
    }
    
    @Override
    public boolean validateRecipient(String recipient) {
        return recipient != null && EMAIL_PATTERN.matcher(recipient).matches();
    }
}