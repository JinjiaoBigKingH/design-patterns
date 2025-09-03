package org.example.factorymethod.payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付结果实体类
 * 封装支付操作的结果信息
 */
public class PaymentResult {
    
    /**
     * 支付状态枚举
     */
    public enum PaymentStatus {
        SUCCESS("支付成功"),
        FAILED("支付失败"),
        PENDING("支付处理中"),
        TIMEOUT("支付超时"),
        CANCELLED("支付取消"),
        INSUFFICIENT_FUNDS("余额不足"),
        INVALID_ACCOUNT("账户无效"),
        LIMIT_EXCEEDED("超出限额"),
        RISK_CONTROL("风控拦截");
        
        private final String description;
        
        PaymentStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    private PaymentStatus status;           // 支付状态
    private String transactionId;           // 交易流水号
    private String orderId;                 // 订单ID
    private BigDecimal amount;              // 支付金额
    private BigDecimal fee;                 // 手续费
    private String paymentType;             // 支付方式
    private LocalDateTime paymentTime;      // 支付时间
    private String message;                 // 结果消息
    private String errorCode;               // 错误码
    
    public PaymentResult() {}
    
    public PaymentResult(PaymentStatus status, String message) {
        this.status = status;
        this.message = message;
        this.paymentTime = LocalDateTime.now();
    }
    
    // 成功结果的静态工厂方法
    public static PaymentResult success(String transactionId, String orderId, 
                                      BigDecimal amount, BigDecimal fee, String paymentType) {
        PaymentResult result = new PaymentResult(PaymentStatus.SUCCESS, "支付成功");
        result.setTransactionId(transactionId);
        result.setOrderId(orderId);
        result.setAmount(amount);
        result.setFee(fee);
        result.setPaymentType(paymentType);
        return result;
    }
    
    // 失败结果的静态工厂方法
    public static PaymentResult failure(PaymentStatus status, String message, String errorCode) {
        PaymentResult result = new PaymentResult(status, message);
        result.setErrorCode(errorCode);
        return result;
    }
    
    // Getters and Setters
    public PaymentStatus getStatus() {
        return status;
    }
    
    public void setStatus(PaymentStatus status) {
        this.status = status;
    }
    
    public String getTransactionId() {
        return transactionId;
    }
    
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
    
    public String getOrderId() {
        return orderId;
    }
    
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public BigDecimal getFee() {
        return fee;
    }
    
    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }
    
    public String getPaymentType() {
        return paymentType;
    }
    
    public void setPaymentType(String paymentType) {
        this.paymentType = paymentType;
    }
    
    public LocalDateTime getPaymentTime() {
        return paymentTime;
    }
    
    public void setPaymentTime(LocalDateTime paymentTime) {
        this.paymentTime = paymentTime;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
    
    public boolean isSuccess() {
        return status == PaymentStatus.SUCCESS;
    }
}