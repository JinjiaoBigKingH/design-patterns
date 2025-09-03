package org.example.factorymethod.notification.impl;

import org.example.factorymethod.notification.Notification;
import java.util.regex.Pattern;

/**
 * 短信通知实现类
 * 模拟实际项目中的短信发送功能
 */
public class SMSNotification implements Notification {
    
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^1[3-9]\\d{9}$");
    
    @Override
    public boolean send(String recipient, String subject, String message) {
        if (!validateRecipient(recipient)) {
            System.err.println("手机号格式无效: " + recipient);
            return false;
        }
        
        // 模拟短信发送逻辑
        System.out.println("=== 短信通知 ===");
        System.out.println("手机号: " + recipient);
        System.out.println("标题: " + subject);
        System.out.println("内容: " + message);
        System.out.println("短信发送成功！");
        System.out.println("===============");
        
        // 在实际项目中，这里会调用短信服务商API
        return true;
    }
    
    @Override
    public String getType() {
        return "SMS";
    }
    
    @Override
    public boolean validateRecipient(String recipient) {
        return recipient != null && PHONE_PATTERN.matcher(recipient).matches();
    }
}