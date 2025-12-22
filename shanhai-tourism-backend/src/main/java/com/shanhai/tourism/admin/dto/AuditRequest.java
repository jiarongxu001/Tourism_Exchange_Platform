package com.shanhai.tourism.admin.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 审核请求DTO
 */
@Data
public class AuditRequest {
    /**
     * 审核结果：1-通过，2-拒绝
     */
    @NotNull(message = "审核结果不能为空")
    private Integer status;

    /**
     * 审核备注
     */
    private String remark;
}
