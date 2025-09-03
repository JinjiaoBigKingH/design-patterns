# 支付系统工厂方法模式实现

## 概述

这是一个基于工厂方法模式的支付系统实现，模拟了实际生产环境中常见的多种支付方式集成场景。该实现包含了完整的支付流程、风控验证、错误处理和批量支付等企业级功能。

## 项目结构

```
src/main/java/org/example/factorymethod/
├── PaymentSystemDemo.java                   # 支付系统演示程序
├── payment/
│   ├── PaymentMethod.java                   # 支付方式接口
│   ├── PaymentInfo.java                     # 支付信息实体
│   ├── PaymentResult.java                   # 支付结果实体
│   ├── impl/                                # 具体支付方式实现
│   │   ├── AlipayPayment.java              # 支付宝支付
│   │   ├── WeChatPayment.java              # 微信支付
│   │   └── BankCardPayment.java            # 银行卡支付
│   ├── factory/                             # 工厂相关
│   │   ├── PaymentFactory.java             # 抽象支付工厂
│   │   └── impl/                            # 具体工厂实现
│   │       ├── AlipayPaymentFactory.java
│   │       ├── WeChatPaymentFactory.java
│   │       └── BankCardPaymentFactory.java
│   └── service/
│       └── PaymentService.java             # 支付业务服务
```

## UML类图

### 支付系统工厂方法模式结构图

```mermaid
classDiagram
    class PaymentMethod {
        <<interface>>
        +pay(orderId: String, amount: BigDecimal, paymentInfo: PaymentInfo): PaymentResult
        +validatePaymentInfo(paymentInfo: PaymentInfo): boolean
        +getPaymentType(): String
        +getFeeRate(): BigDecimal
        +requiresPassword(): boolean
        +getPaymentLimit(): BigDecimal
    }
    
    class PaymentInfo {
        -account: String
        -password: String
        -verificationCode: String
        -realName: String
        -idCard: String
        -bankCode: String
        -deviceId: String
        +getAccount(): String
        +getPassword(): String
        +getVerificationCode(): String
        +getRealName(): String
        +getIdCard(): String
        +getBankCode(): String
        +getDeviceId(): String
    }
    
    class PaymentResult {
        <<enumeration>> PaymentStatus
        -status: PaymentStatus
        -transactionId: String
        -orderId: String
        -amount: BigDecimal
        -fee: BigDecimal
        -paymentType: String
        -paymentTime: LocalDateTime
        -message: String
        -errorCode: String
        +success(): PaymentResult
        +failure(): PaymentResult
        +isSuccess(): boolean
    }
    
    class PaymentFactory {
        <<abstract>>
        +createPaymentMethod(): PaymentMethod
        +processPayment(orderId: String, amount: BigDecimal, paymentInfo: PaymentInfo): PaymentResult
        +getSupportedPaymentType(): String
        +getFeeRate(): BigDecimal
        +getPaymentLimit(): BigDecimal
        +requiresPassword(): boolean
    }
    
    class AlipayPayment {
        -ALIPAY_ACCOUNT_PATTERN: Pattern
        -FEE_RATE: BigDecimal
        -PAYMENT_LIMIT: BigDecimal
        +pay(orderId: String, amount: BigDecimal, paymentInfo: PaymentInfo): PaymentResult
        +validatePaymentInfo(paymentInfo: PaymentInfo): boolean
        +getPaymentType(): String
        +getFeeRate(): BigDecimal
        +requiresPassword(): boolean
        +getPaymentLimit(): BigDecimal
    }
    
    class WeChatPayment {
        -WECHAT_ACCOUNT_PATTERN: Pattern
        -FEE_RATE: BigDecimal
        -PAYMENT_LIMIT: BigDecimal
        +pay(orderId: String, amount: BigDecimal, paymentInfo: PaymentInfo): PaymentResult
        +validatePaymentInfo(paymentInfo: PaymentInfo): boolean
        +getPaymentType(): String
        +getFeeRate(): BigDecimal
        +requiresPassword(): boolean
        +getPaymentLimit(): BigDecimal
    }
    
    class BankCardPayment {
        -BANK_CARD_PATTERN: Pattern
        -FEE_RATE: BigDecimal
        -PAYMENT_LIMIT: BigDecimal
        +pay(orderId: String, amount: BigDecimal, paymentInfo: PaymentInfo): PaymentResult
        +validatePaymentInfo(paymentInfo: PaymentInfo): boolean
        +getPaymentType(): String
        +getFeeRate(): BigDecimal
        +requiresPassword(): boolean
        +getPaymentLimit(): BigDecimal
        +determineBankCode(cardNumber: String): String
        +getBankName(bankCode: String): String
        +maskBankCard(cardNumber: String): String
        +maskName(name: String): String
    }
    
    class AlipayPaymentFactory {
        +createPaymentMethod(): PaymentMethod
        +getSupportedPaymentType(): String
    }
    
    class WeChatPaymentFactory {
        +createPaymentMethod(): PaymentMethod
        +getSupportedPaymentType(): String
    }
    
    class BankCardPaymentFactory {
        +createPaymentMethod(): PaymentMethod
        +getSupportedPaymentType(): String
    }
    
    class PaymentService {
        -paymentFactories: Map~String, PaymentFactory~
        -orderIdGenerator: AtomicLong
        +processPayment(paymentType: String, orderId: String, amount: BigDecimal, paymentInfo: PaymentInfo): PaymentResult
        +createOrderAndPay(paymentType: String, amount: BigDecimal, paymentInfo: PaymentInfo, productName: String): PaymentResult
        +batchPayment(payments: PaymentRequest[]): BatchPaymentResult
        +getPaymentMethodInfo(paymentType: String): PaymentMethodInfo
        +getSupportedPaymentTypes(): String[]
    }
    
    PaymentMethod <|.. AlipayPayment
    PaymentMethod <|.. WeChatPayment
    PaymentMethod <|.. BankCardPayment
    
    PaymentFactory <|-- AlipayPaymentFactory
    PaymentFactory <|-- WeChatPaymentFactory
    PaymentFactory <|-- BankCardPaymentFactory
    
    AlipayPaymentFactory ..> AlipayPayment : creates
    WeChatPaymentFactory ..> WeChatPayment : creates
    BankCardPaymentFactory ..> BankCardPayment : creates
    
    PaymentService --> PaymentFactory : uses
    PaymentFactory ..> PaymentMethod : creates
    PaymentMethod --> PaymentInfo : uses
    PaymentMethod --> PaymentResult : returns
```

### 支付流程时序图

```mermaid
sequenceDiagram
    participant Client
    participant PaymentService
    participant PaymentFactory
    participant PaymentMethod
    participant ThirdPartyAPI
    
    Client->>PaymentService: createOrderAndPay(paymentType, amount, paymentInfo, productName)
    PaymentService->>PaymentService: generateOrderId()
    PaymentService->>PaymentService: processPayment(paymentType, orderId, amount, paymentInfo)
    PaymentService->>PaymentService: getPaymentFactory(paymentType)
    PaymentService->>PaymentFactory: processPayment(orderId, amount, paymentInfo)
    
    PaymentFactory->>PaymentFactory: validateParameters(orderId, amount, paymentInfo)
    PaymentFactory->>PaymentFactory: createPaymentMethod()
    PaymentFactory->>PaymentMethod: new()
    PaymentMethod-->>PaymentFactory: paymentMethod
    
    PaymentFactory->>PaymentMethod: getPaymentLimit()
    PaymentMethod-->>PaymentFactory: limit
    PaymentFactory->>PaymentFactory: checkPaymentLimit(amount, limit)
    
    PaymentFactory->>PaymentMethod: pay(orderId, amount, paymentInfo)
    PaymentMethod->>PaymentMethod: validatePaymentInfo(paymentInfo)
    PaymentMethod->>PaymentMethod: checkBusinessRules(amount, paymentInfo)
    PaymentMethod->>ThirdPartyAPI: processPayment()
    ThirdPartyAPI-->>PaymentMethod: paymentResponse
    PaymentMethod->>PaymentMethod: generateTransactionId()
    PaymentMethod-->>PaymentFactory: PaymentResult
    
    PaymentFactory->>PaymentFactory: logPaymentResult(result)
    PaymentFactory-->>PaymentService: PaymentResult
    PaymentService-->>Client: PaymentResult
```

### 批量支付流程图

```mermaid
flowchart TD
    A[Client调用batchPayment] --> B[验证批量请求列表]
    B --> C{列表是否为空}
    C -->|YES| D[返回错误结果]
    C -->|NO| E[初始化计数器]
    E --> F[遍历支付请求列表]
    F --> G[处理单个支付请求]
    G --> H[调用processPayment]
    H --> I{支付是否成功}
    I -->|YES| J[成功计数+1]
    I -->|NO| K[记录错误信息]
    J --> L{是否还有请求}
    K --> L
    L -->|YES| F
    L -->|NO| M[生成批量支付结果]
    M --> N[返回结果给Client]
```

## 核心组件详解

### 1. 产品接口层 (Product Interface)

#### PaymentMethod 接口
定义所有支付方式的统一行为，包括：
- `pay()`: 执行支付的核心方法
- `validatePaymentInfo()`: 验证支付信息格式
- `getFeeRate()`: 获取手续费率
- `getPaymentLimit()`: 获取支付限额
- `requiresPassword()`: 是否需要密码验证

### 2. 具体产品实现 (Concrete Products)

#### AlipayPayment (支付宝支付)
- 支持邮箱和手机号作为账号
- 手续费率: 0.6%
- 单笔限额: 5万元
- 大额支付需要短信验证码
- 模拟支付宝特有的业务规则

#### WeChatPayment (微信支付)
- 支持手机号和微信号
- 手续费率: 0.6%
- 单笔限额: 2万元
- 需要设备验证（指纹/面容）
- 大额支付需要实名认证

#### BankCardPayment (银行卡支付)
- 支持16-19位银行卡号
- 手续费率: 0.3%（银行卡费率较低）
- 单笔限额: 10万元
- 必须提供持卡人姓名和身份证号
- 银行卡号脱敏显示
- 自动识别发卡银行

### 3. 抽象工厂 (Abstract Factory)

#### PaymentFactory 抽象类
- 定义工厂方法 `createPaymentMethod()`
- 提供模板方法 `processPayment()` 统一支付流程
- 包含通用的参数验证和异常处理逻辑
- 提供支付限额检查等公共功能

### 4. 具体工厂 (Concrete Factories)

每个支付方式对应一个具体工厂：
- `AlipayPaymentFactory`: 创建支付宝支付实例
- `WeChatPaymentFactory`: 创建微信支付实例
- `BankCardPaymentFactory`: 创建银行卡支付实例

### 5. 业务服务层 (Business Service)

#### PaymentService
- 统一的支付业务入口
- 工厂注册和管理
- 订单创建和支付流程
- 批量支付处理
- 支付方式信息查询

## 企业级特性

### 1. 完整的数据模型
- **PaymentInfo**: 支持多种支付信息（账号、密码、验证码、实名信息、设备ID等）
- **PaymentResult**: 详细的支付结果（状态、流水号、手续费、错误码等）
- **支付状态枚举**: 成功、失败、处理中、超时、取消、余额不足等

### 2. 业务规则验证
- 账号格式验证（邮箱、手机号、银行卡号）
- 支付限额检查
- 密码强度验证
- 实名认证要求
- 大额支付风控

### 3. 安全特性
- 银行卡号脱敏显示
- 姓名脱敏处理
- 设备指纹验证
- 短信验证码校验
- 风控拦截机制

### 4. 错误处理
- 详细的错误码体系
- 多层级异常捕获
- 用户友好的错误信息
- 完整的日志记录

### 5. 生产级功能
- 批量支付处理
- 订单号自动生成
- 支付方式动态查询
- 手续费自动计算
- 交易流水号生成

## 运行演示

```bash
# 编译项目
javac -cp . org/example/factorymethod/PaymentSystemDemo.java

# 运行演示
java org.example.factorymethod.PaymentSystemDemo
```

## 演示场景

1. **支付宝支付**: 大额支付需要验证码
2. **微信支付**: 需要设备验证和实名认证
3. **银行卡支付**: 完整的银行卡验证流程
4. **错误处理**: 各种参数验证和业务规则检查
5. **批量支付**: 模拟商家批量提现场景
6. **支付方式查询**: 动态获取支付方式信息

## 实际生产应用

### 1. 电商平台集成
```java
@Service
public class OrderPaymentService {
    @Autowired
    private PaymentService paymentService;
    
    public PaymentResult processOrderPayment(Order order, PaymentInfo paymentInfo) {
        return paymentService.createOrderAndPay(
            order.getPaymentType(),
            order.getAmount(),
            paymentInfo,
            order.getProductName()
        );
    }
}
```

### 2. Spring Boot配置
```java
@Configuration
public class PaymentConfig {
    
    @Bean
    @ConditionalOnProperty(name = "payment.alipay.enabled", havingValue = "true")
    public AlipayPaymentFactory alipayPaymentFactory() {
        return new AlipayPaymentFactory();
    }
    
    @Bean
    @ConditionalOnProperty(name = "payment.wechat.enabled", havingValue = "true")
    public WeChatPaymentFactory wechatPaymentFactory() {
        return new WeChatPaymentFactory();
    }
}
```

### 3. 数据库集成
```sql
-- 支付配置表
CREATE TABLE payment_config (
    id BIGINT PRIMARY KEY,
    payment_type VARCHAR(50) NOT NULL,
    fee_rate DECIMAL(5,4) NOT NULL,
    payment_limit DECIMAL(15,2) NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 支付记录表
CREATE TABLE payment_record (
    id BIGINT PRIMARY KEY,
    transaction_id VARCHAR(100) UNIQUE NOT NULL,
    order_id VARCHAR(50) NOT NULL,
    payment_type VARCHAR(50) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    fee DECIMAL(15,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## 扩展示例

### 新增Apple Pay支付

1. **实现支付方式**:
```java
public class ApplePayPayment implements PaymentMethod {
    // 实现Apple Pay特有的业务逻辑
}
```

2. **创建对应工厂**:
```java
public class ApplePayPaymentFactory extends PaymentFactory {
    @Override
    public PaymentMethod createPaymentMethod() {
        return new ApplePayPayment();
    }
}
```

3. **注册到服务**:
```java
paymentService.registerPaymentFactory(new ApplePayPaymentFactory());
```

### 工厂方法模式 vs 简单工厂模式对比图

```mermaid
classDiagram
    %% 简单工厂模式
    subgraph "简单工厂模式 (不推荐)"
        class SimplePaymentFactory {
            +createPayment(type: String): PaymentMethod
        }
        
        class PaymentMethodA1
        class PaymentMethodB1
        class PaymentMethodC1
        
        SimplePaymentFactory ..> PaymentMethodA1
        SimplePaymentFactory ..> PaymentMethodB1
        SimplePaymentFactory ..> PaymentMethodC1
    end
    
    %% 工厂方法模式
    subgraph "工厂方法模式 (推荐)"
        class PaymentFactory2 {
            <<abstract>>
            +createPaymentMethod(): PaymentMethod
        }
        
        class AlipayFactory2 {
            +createPaymentMethod(): PaymentMethod
        }
        
        class WeChatFactory2 {
            +createPaymentMethod(): PaymentMethod
        }
        
        class BankFactory2 {
            +createPaymentMethod(): PaymentMethod
        }
        
        class PaymentMethodA2
        class PaymentMethodB2
        class PaymentMethodC2
        
        PaymentFactory2 <|-- AlipayFactory2
        PaymentFactory2 <|-- WeChatFactory2
        PaymentFactory2 <|-- BankFactory2
        
        AlipayFactory2 ..> PaymentMethodA2
        WeChatFactory2 ..> PaymentMethodB2
        BankFactory2 ..> PaymentMethodC2
    end
```

### 系统架构层次图

```mermaid
flowchart TB
    subgraph "应用层 (Application Layer)"
        A1[PaymentSystemDemo]
        A2[Controller层]
    end
    
    subgraph "业务服务层 (Service Layer)"
        B1[PaymentService]
        B2[OrderService]
        B3[NotificationService]
    end
    
    subgraph "工厂层 (Factory Layer)"
        C1[PaymentFactory抽象类]
        C2[AlipayPaymentFactory]
        C3[WeChatPaymentFactory]
        C4[BankCardPaymentFactory]
    end
    
    subgraph "实现层 (Implementation Layer)"
        D1[PaymentMethod接口]
        D2[AlipayPayment]
        D3[WeChatPayment]
        D4[BankCardPayment]
    end
    
    subgraph "数据层 (Data Layer)"
        E1[PaymentInfo]
        E2[PaymentResult]
        E3[配置信息]
    end
    
    subgraph "第三方层 (Third Party Layer)"
        F1[支付宝API]
        F2[微信支付API]
        F3[银行接口]
    end
    
    A1 --> B1
    A2 --> B1
    B1 --> C1
    B2 --> B1
    B3 --> B1
    
    C1 --> C2
    C1 --> C3
    C1 --> C4
    
    C2 --> D2
    C3 --> D3
    C4 --> D4
    
    D1 --> D2
    D1 --> D3
    D1 --> D4
    
    D2 --> E1
    D2 --> E2
    D3 --> E1
    D3 --> E2
    D4 --> E1
    D4 --> E2
    
    D2 --> F1
    D3 --> F2
    D4 --> F3
    
    E3 --> C2
    E3 --> C3
    E3 --> C4
```

## 设计模式优势

### 1. 开闭原则
- 新增支付方式无需修改现有代码
- 支付业务逻辑封装在各自的类中

### 2. 单一职责原则
- 每个支付工厂只负责创建一种支付方式
- 每个支付实现只处理自己的业务逻辑

### 3. 依赖倒置原则
- 客户端依赖抽象接口而不是具体实现
- 通过工厂方法解耦创建过程

### 4. 可扩展性
- 支持动态添加新的支付方式
- 支持运行时配置支付方式开关

## 最佳实践

1. **统一异常处理**: 使用统一的错误码体系
2. **日志记录**: 完整的支付流程日志
3. **监控指标**: 支付成功率、响应时间等
4. **幂等性**: 防止重复支付
5. **事务管理**: 确保数据一致性
6. **配置外置**: 支付参数可配置化

这个支付系统展示了工厂方法模式在实际生产环境中的强大应用，具备了企业级系统的完整特性和扩展能力。