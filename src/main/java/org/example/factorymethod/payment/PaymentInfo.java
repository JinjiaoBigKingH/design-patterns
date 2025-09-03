package org.example.factorymethod.payment;

/**
 * 支付信息实体类
 * 封装支付所需的各种信息
 */
public class PaymentInfo {
    
    private String account;         // 账号（手机号、邮箱、银行卡号等）
    private String password;        // 支付密码
    private String verificationCode; // 验证码
    private String realName;        // 真实姓名
    private String idCard;          // 身份证号
    private String bankCode;        // 银行编码
    private String deviceId;        // 设备ID（用于风控）
    
    public PaymentInfo() {}
    
    public PaymentInfo(String account, String password) {
        this.account = account;
        this.password = password;
    }
    
    public PaymentInfo(String account, String password, String verificationCode) {
        this.account = account;
        this.password = password;
        this.verificationCode = verificationCode;
    }
    
    // Getters and Setters
    public String getAccount() {
        return account;
    }
    
    public void setAccount(String account) {
        this.account = account;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getVerificationCode() {
        return verificationCode;
    }
    
    public void setVerificationCode(String verificationCode) {
        this.verificationCode = verificationCode;
    }
    
    public String getRealName() {
        return realName;
    }
    
    public void setRealName(String realName) {
        this.realName = realName;
    }
    
    public String getIdCard() {
        return idCard;
    }
    
    public void setIdCard(String idCard) {
        this.idCard = idCard;
    }
    
    public String getBankCode() {
        return bankCode;
    }
    
    public void setBankCode(String bankCode) {
        this.bankCode = bankCode;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
}