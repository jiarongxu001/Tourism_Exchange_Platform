package com.shanhai.tourism.community.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 帖子发布/编辑请求DTO
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@Schema(description = "帖子发布/编辑请求")
public class PostRequest {

    @Schema(description = "帖子ID（编辑时必填）")
    private Long id;

    @Schema(description = "帖子标题", required = true)
    @NotBlank(message = "帖子标题不能为空")
    @Size(max = 200, message = "标题不能超过200个字符")
    private String title;

    @Schema(description = "帖子内容", required = true)
    @NotBlank(message = "帖子内容不能为空")
    private String content;

    @Schema(description = "关联景点ID")
    private Long attractionId;

    @Schema(description = "帖子类型：1-游记，2-攻略，3-问答，4-其他", required = true)
    @NotNull(message = "帖子类型不能为空")
    private Integer type;

    @Schema(description = "图片列表（JSON数组字符串）")
    private String images;

    @Schema(description = "标签（逗号分隔）")
    private String tags;
}
