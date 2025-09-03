package org.example.factorymethod.notification.service;

import org.example.factorymethod.notification.factory.NotificationFactory;
import org.example.factorymethod.notification.factory.impl.EmailNotificationFactory;
import org.example.factorymethod.notification.factory.impl.SMSNotificationFactory;
import org.example.factorymethod.notification.factory.impl.WeChatNotificationFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * 通知服务类 - 实际项目中的业务层
 * 这个类展示了工厂方法模式在实际业务场景中的应用
 * 通常在Spring项目中会标注@Service注解
 */
public class NotificationService {
    
    // 工厂注册表 - 在实际项目中可能通过Spring容器管理
    private final Map<String, NotificationFactory> factoryMap;
    
    public NotificationService() {
        factoryMap = new HashMap<>();
        registerFactory(new EmailNotificationFactory());
        registerFactory(new SMSNotificationFactory());
        registerFactory(new WeChatNotificationFactory());
    }
    
    /**
     * 注册通知工厂
     * 在实际项目中，这可能通过依赖注入或配置文件实现
     * 
     * @param factory 通知工厂
     */
    private void registerFactory(NotificationFactory factory) {
        factoryMap.put(factory.getSupportedType(), factory);
    }
    
    /**
     * 发送通知 - 主要业务方法
     * 根据通知类型选择合适的工厂创建通知实例并发送
     * 
     * @param type 通知类型
     * @param recipient 接收者
     * @param subject 主题
     * @param message 消息内容
     * @return 发送结果
     */
    public boolean sendNotification(String type, String recipient, String subject, String message) {
        if (type == null || type.trim().isEmpty()) {
            System.err.println("通知类型不能为空");
            return false;
        }
        
        NotificationFactory factory = factoryMap.get(type.toUpperCase());
        if (factory == null) {
            System.err.println("不支持的通知类型: " + type);
            System.out.println("支持的类型: " + factoryMap.keySet());
            return false;
        }
        
        return factory.sendNotification(recipient, subject, message);
    }
    
    /**
     * 批量发送通知
     * 实际项目中常见的批量操作
     * 
     * @param type 通知类型
     * @param recipients 接收者列表
     * @param subject 主题
     * @param message 消息内容
     * @return 成功发送的数量
     */
    public int sendBatchNotification(String type, String[] recipients, String subject, String message) {
        if (recipients == null || recipients.length == 0) {
            System.err.println("接收者列表不能为空");
            return 0;
        }
        
        int successCount = 0;
        for (String recipient : recipients) {
            if (sendNotification(type, recipient, subject, message)) {
                successCount++;
            }
        }
        
        System.out.println("批量发送完成 - 成功: " + successCount + "/" + recipients.length);
        return successCount;
    }
    
    /**
     * 获取支持的通知类型
     * @return 支持的通知类型
     */
    public String[] getSupportedTypes() {
        return factoryMap.keySet().toArray(new String[0]);
    }
}