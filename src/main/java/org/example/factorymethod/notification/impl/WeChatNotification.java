package org.example.factorymethod.notification.impl;

import org.example.factorymethod.notification.Notification;
import java.util.regex.Pattern;

/**
 * 微信通知实现类
 * 模拟实际项目中的微信推送功能
 */
public class WeChatNotification implements Notification {
    
    private static final Pattern WECHAT_PATTERN = 
        Pattern.compile("^[a-zA-Z][a-zA-Z0-9_-]{5,19}$");
    
    @Override
    public boolean send(String recipient, String subject, String message) {
        if (!validateRecipient(recipient)) {
            System.err.println("微信号格式无效: " + recipient);
            return false;
        }
        
        // 模拟微信推送逻辑
        System.out.println("=== 微信通知 ===");
        System.out.println("微信号: " + recipient);
        System.out.println("标题: " + subject);
        System.out.println("内容: " + message);
        System.out.println("微信推送成功！");
        System.out.println("===============");
        
        // 在实际项目中，这里会调用微信公众号或企业微信API
        return true;
    }
    
    @Override
    public String getType() {
        return "WECHAT";
    }
    
    @Override
    public boolean validateRecipient(String recipient) {
        return recipient != null && WECHAT_PATTERN.matcher(recipient).matches();
    }
}