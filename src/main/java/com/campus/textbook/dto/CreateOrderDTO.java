package com.campus.textbook.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 创建订单入参。
 */
public class CreateOrderDTO {

    @NotNull(message = "请选择要购买的教材")
    private Long textbookId;

    @NotNull(message = "请填写购买数量")
    @Min(value = 1, message = "购买数量至少为 1")
    @Max(value = 5, message = "单笔订单最多购买 5 本")
    private Integer quantity = 1;

    @NotBlank(message = "请选择交易方式")
    private String tradeMethod;

    @NotBlank(message = "请填写取货人 / 收货人")
    @Size(max = 50, message = "取货人姓名过长")
    private String receiverName;

    @NotBlank(message = "请填写联系电话")
    @Size(max = 20, message = "联系电话过长")
    private String receiverPhone;

    @Size(max = 255, message = "地址过长")
    private String address;

    @Size(max = 255, message = "备注过长")
    private String remark;

    public Long getTextbookId() { return textbookId; }
    public void setTextbookId(Long textbookId) { this.textbookId = textbookId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getTradeMethod() { return tradeMethod; }
    public void setTradeMethod(String tradeMethod) { this.tradeMethod = tradeMethod; }
    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
    public String getReceiverPhone() { return receiverPhone; }
    public void setReceiverPhone(String receiverPhone) { this.receiverPhone = receiverPhone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
