# 工厂方法模式 (Factory Method Pattern)

## 概述

工厂方法模式是一种创建型设计模式，它提供了一种创建对象的最佳方式。在工厂方法模式中，我们在创建对象时不会对客户端暴露创建逻辑，并且是通过使用一个共同的接口来指向新创建的对象。

## 项目结构

```
src/main/java/org/example/factorymethod/
├── FactoryMethodDemo.java                    # 演示类
├── notification/
│   ├── Notification.java                     # 产品接口
│   ├── impl/                                  # 具体产品实现
│   │   ├── EmailNotification.java           # 邮件通知
│   │   ├── SMSNotification.java             # 短信通知
│   │   └── WeChatNotification.java          # 微信通知
│   ├── factory/                              # 工厂相关
│   │   ├── NotificationFactory.java         # 抽象工厂
│   │   └── impl/                             # 具体工厂实现
│   │       ├── EmailNotificationFactory.java
│   │       ├── SMSNotificationFactory.java
│   │       └── WeChatNotificationFactory.java
│   └── service/
│       └── NotificationService.java         # 业务服务层
```

## UML类图

### 工厂方法模式结构图

```mermaid
classDiagram
    class Notification {
        <<interface>>
        +send(recipient: String, subject: String, message: String): boolean
        +getType(): String
        +validateRecipient(recipient: String): boolean
    }
    
    class NotificationFactory {
        <<abstract>>
        +createNotification(): Notification
        +sendNotification(recipient: String, subject: String, message: String): boolean
        +getSupportedType(): String
    }
    
    class EmailNotification {
        -EMAIL_PATTERN: Pattern
        +send(recipient: String, subject: String, message: String): boolean
        +getType(): String
        +validateRecipient(recipient: String): boolean
    }
    
    class SMSNotification {
        -PHONE_PATTERN: Pattern
        +send(recipient: String, subject: String, message: String): boolean
        +getType(): String
        +validateRecipient(recipient: String): boolean
    }
    
    class WeChatNotification {
        -WECHAT_PATTERN: Pattern
        +send(recipient: String, subject: String, message: String): boolean
        +getType(): String
        +validateRecipient(recipient: String): boolean
    }
    
    class EmailNotificationFactory {
        +createNotification(): Notification
        +getSupportedType(): String
    }
    
    class SMSNotificationFactory {
        +createNotification(): Notification
        +getSupportedType(): String
    }
    
    class WeChatNotificationFactory {
        +createNotification(): Notification
        +getSupportedType(): String
    }
    
    class NotificationService {
        -factoryMap: Map~String, NotificationFactory~
        +sendNotification(type: String, recipient: String, subject: String, message: String): boolean
        +sendBatchNotification(type: String, recipients: String[], subject: String, message: String): int
        +getSupportedTypes(): String[]
    }
    
    Notification <|.. EmailNotification
    Notification <|.. SMSNotification
    Notification <|.. WeChatNotification
    
    NotificationFactory <|-- EmailNotificationFactory
    NotificationFactory <|-- SMSNotificationFactory
    NotificationFactory <|-- WeChatNotificationFactory
    
    EmailNotificationFactory ..> EmailNotification : creates
    SMSNotificationFactory ..> SMSNotification : creates
    WeChatNotificationFactory ..> WeChatNotification : creates
    
    NotificationService --> NotificationFactory : uses
    NotificationFactory ..> Notification : creates
```

### 工厂方法模式协作图

```mermaid
sequenceDiagram
    participant Client
    participant NotificationService
    participant NotificationFactory
    participant ConcreteNotification
    
    Client->>NotificationService: sendNotification(type, recipient, subject, message)
    NotificationService->>NotificationService: getFactory(type)
    NotificationService->>NotificationFactory: sendNotification(recipient, subject, message)
    NotificationFactory->>NotificationFactory: createNotification()
    NotificationFactory->>ConcreteNotification: new()
    ConcreteNotification-->>NotificationFactory: notification
    NotificationFactory->>ConcreteNotification: send(recipient, subject, message)
    ConcreteNotification-->>NotificationFactory: result
    NotificationFactory-->>NotificationService: result
    NotificationService-->>Client: result
```

## 核心组件

### 1. 产品接口 (Product Interface)
- `Notification`: 定义所有通知类型的统一接口

### 2. 具体产品 (Concrete Products)
- `EmailNotification`: 邮件通知实现
- `SMSNotification`: 短信通知实现
- `WeChatNotification`: 微信通知实现

### 3. 抽象工厂 (Abstract Factory)
- `NotificationFactory`: 定义创建产品的抽象方法

### 4. 具体工厂 (Concrete Factories)
- `EmailNotificationFactory`: 创建邮件通知
- `SMSNotificationFactory`: 创建短信通知
- `WeChatNotificationFactory`: 创建微信通知

### 5. 业务服务 (Business Service)
- `NotificationService`: 统一的业务入口，管理所有工厂

### 通知系统架构图

```mermaid
flowchart TD
    subgraph "客户端层"
        A1[Web应用]
        A2[移动App]
        A3[第三方系统]
    end
    
    subgraph "业务服务层"
        B1[NotificationService]
        B2[消息队列]
        B3[定时任务]
    end
    
    subgraph "工厂注册中心"
        C1[Factory Registry]
        C2[EmailNotificationFactory]
        C3[SMSNotificationFactory]
        C4[WeChatNotificationFactory]
    end
    
    subgraph "通知实现层"
        D1[EmailNotification]
        D2[SMSNotification]
        D3[WeChatNotification]
    end
    
    subgraph "第三方服务"
        E1[SMTP服务器]
        E2[短信服务商]
        E3[微信API]
    end
    
    A1 --> B1
    A2 --> B1
    A3 --> B1
    
    B1 --> C1
    B2 --> B1
    B3 --> B1
    
    C1 --> C2
    C1 --> C3
    C1 --> C4
    
    C2 --> D1
    C3 --> D2
    C4 --> D3
    
    D1 --> E1
    D2 --> E2
    D3 --> E3
```

### 扩展新通知类型流程图

```mermaid
flowchart LR
    A[需要新增通知类型] --> B[定义新的通知实现类]
    B --> C[实现Notification接口]
    C --> D[创建对应的Factory类]
    D --> E[继承NotificationFactory抽象类]
    E --> F[在NotificationService中注册Factory]
    F --> G[新通知类型可用]
    
    style A fill:#ff9999
    style G fill:#99ff99
```

## 设计亮点

### 1. 贴近实际生产环境
- 完整的参数验证逻辑
- 异常处理机制
- 日志记录功能
- 批量操作支持

### 2. 可扩展性强
- 新增通知类型只需要：
  1. 实现 `Notification` 接口
  2. 创建对应的工厂类
  3. 在 `NotificationService` 中注册

### 3. 符合设计原则
- **单一职责原则**: 每个工厂只负责创建一种产品
- **开闭原则**: 对扩展开放，对修改关闭
- **依赖倒置原则**: 依赖抽象而不是具体实现

## 运行演示

```bash
# 编译项目
mvn compile

# 运行演示
mvn exec:java -Dexec.mainClass="org.example.factorymethod.FactoryMethodDemo"
```

## 实际应用场景

1. **消息通知系统**: 邮件、短信、推送通知
2. **数据库连接**: MySQL、Oracle、PostgreSQL驱动
3. **日志系统**: 文件日志、数据库日志、远程日志
4. **支付系统**: 支付宝、微信支付、银联支付
5. **文件解析**: Excel、CSV、JSON、XML解析器
6. **缓存系统**: Redis、Memcached、本地缓存

## 与其他模式的对比

### 简单工厂 vs 工厂方法
- **简单工厂**: 一个工厂类负责创建所有产品
- **工厂方法**: 每个具体工厂负责创建一种产品
- **工厂方法的优势**: 更好的可扩展性和单一职责

### 工厂方法 vs 抽象工厂
- **工厂方法**: 创建一个产品族的一个产品
- **抽象工厂**: 创建多个产品族的多个产品

## 优势总结

1. **解耦**: 分离了对象的创建和使用
2. **扩展性**: 添加新产品类型无需修改现有代码
3. **可维护性**: 每个工厂职责单一，易于维护
4. **灵活性**: 运行时决定创建哪种具体产品

## 注意事项

1. **类的数量增加**: 每增加一个产品就需要增加一个工厂
2. **复杂度提升**: 相比简单工厂，代码结构更复杂
3. **使用场景**: 适合产品种类较多且需要经常扩展的场景

## 在Spring框架中的应用

在实际的Spring项目中，可以这样使用：

```java
@Service
public class NotificationService {
    
    @Autowired
    private List<NotificationFactory> factories;
    
    // 其他代码...
}

@Component
public class EmailNotificationFactory extends NotificationFactory {
    // 实现代码...
}
```

通过Spring的依赖注入，可以自动管理所有的工厂实例，使代码更加简洁和可维护。