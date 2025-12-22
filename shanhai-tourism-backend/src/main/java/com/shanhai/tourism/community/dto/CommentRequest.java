package com.shanhai.tourism.community.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 评论请求DTO
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@Schema(description = "评论请求")
public class CommentRequest {

    @Schema(description = "评论目标类型：1-帖子，2-景点", required = true)
    @NotNull(message = "评论目标类型不能为空")
    private Integer targetType;

    @Schema(description = "评论目标ID", required = true)
    @NotNull(message = "评论目标ID不能为空")
    private Long targetId;

    @Schema(description = "父评论ID（0表示一级评论）")
    private Long parentId = 0L;

    @Schema(description = "回复给谁（用户ID）")
    private Long replyToUserId;

    @Schema(description = "评论内容", required = true)
    @NotBlank(message = "评论内容不能为空")
    private String content;

    @Schema(description = "图片列表（JSON数组字符串）")
    private String images;
}
