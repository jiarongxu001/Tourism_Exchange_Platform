package com.shanhai.tourism.community.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论响应DTO
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@Schema(description = "评论响应")
public class CommentResponse {

    @Schema(description = "评论ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "用户头像")
    private String userAvatar;

    @Schema(description = "评论目标类型：1-帖子，2-景点")
    private Integer targetType;

    @Schema(description = "评论目标ID")
    private Long targetId;

    @Schema(description = "父评论ID（0表示一级评论）")
    private Long parentId;

    @Schema(description = "回复给谁（用户ID）")
    private Long replyToUserId;

    @Schema(description = "回复给谁（用户名）")
    private String replyToUsername;

    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "图片列表（JSON数组字符串）")
    private String images;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "子评论列表")
    private List<CommentResponse> children;

    @Schema(description = "当前用户是否已点赞")
    private Boolean isLiked;
}
