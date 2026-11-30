package com.campus.textbook.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 提交举报入参。
 */
public class ReportCreateDTO {

    @NotBlank(message = "缺少举报对象类型")
    private String targetType;

    @NotNull(message = "缺少举报对象")
    private Long targetId;

    @NotBlank(message = "请选择举报理由")
    @Size(max = 50, message = "举报理由过长")
    private String reason;

    @Size(max = 500, message = "补充说明不能超过 500 字")
    private String content;

    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }
    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
