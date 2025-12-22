package com.shanhai.tourism.collection.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收藏响应DTO
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@Schema(description = "收藏响应")
public class CollectionResponse {

    @Schema(description = "收藏ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "收藏目标类型：1-帖子，2-景点")
    private Integer targetType;

    @Schema(description = "收藏目标ID")
    private Long targetId;

    @Schema(description = "收藏夹名称")
    private String folderName;

    @Schema(description = "收藏时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    // 目标详情信息
    @Schema(description = "目标标题/名称")
    private String targetTitle;

    @Schema(description = "目标描述/内容")
    private String targetDescription;

    @Schema(description = "目标图片")
    private String targetImages;

    @Schema(description = "目标作者/负责人")
    private String targetAuthor;

    @Schema(description = "目标浏览数")
    private Integer targetViewCount;

    @Schema(description = "目标点赞数")
    private Integer targetLikeCount;
}
