package com.shanhai.tourism.community.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 帖子审核请求DTO
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@Schema(description = "帖子审核请求")
public class PostAuditRequest {

    @Schema(description = "帖子ID", required = true)
    @NotNull(message = "帖子ID不能为空")
    private Long postId;

    @Schema(description = "审核状态：1-通过，0-拒绝", required = true)
    @NotNull(message = "审核状态不能为空")
    private Integer status;

    @Schema(description = "审核备注")
    private String remark;
}
