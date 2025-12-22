package com.shanhai.tourism.attraction.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 景点审核请求DTO
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@Schema(description = "景点审核请求")
public class AttractionAuditRequest {

    @Schema(description = "景点ID", required = true)
    @NotNull(message = "景点ID不能为空")
    private Long attractionId;

    @Schema(description = "审核状态：1-通过，0-拒绝", required = true)
    @NotNull(message = "审核状态不能为空")
    private Integer status;

    @Schema(description = "审核意见")
    private String remark;
}
