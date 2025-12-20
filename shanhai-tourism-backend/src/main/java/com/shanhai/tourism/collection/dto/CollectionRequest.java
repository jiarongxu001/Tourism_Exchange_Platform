package com.shanhai.tourism.collection.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 收藏请求DTO
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@Schema(description = "收藏请求")
public class CollectionRequest {

    @Schema(description = "收藏目标类型：1-帖子，2-景点", required = true)
    @NotNull(message = "收藏目标类型不能为空")
    private Integer targetType;

    @Schema(description = "收藏目标ID", required = true)
    @NotNull(message = "收藏目标ID不能为空")
    private Long targetId;

    @Schema(description = "收藏夹名称")
    private String folderName;
}
