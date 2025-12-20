package com.shanhai.tourism.community.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 帖子查询请求DTO
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@Schema(description = "帖子查询请求")
public class PostQueryRequest {

    @Schema(description = "关键词（标题、内容）")
    private String keyword;

    @Schema(description = "帖子类型：1-游记，2-攻略，3-问答，4-其他")
    private Integer type;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "景点ID")
    private Long attractionId;

    @Schema(description = "标签")
    private String tag;

    @Schema(description = "状态：0-删除，1-正常，2-审核中")
    private Integer status;

    @Schema(description = "是否只看精华：0-否，1-是")
    private Integer isEssence;

    @Schema(description = "排序字段（viewCount-浏览量，likeCount-点赞数，commentCount-评论数，createTime-创建时间）")
    private String orderBy = "createTime";

    @Schema(description = "排序方式（asc-升序，desc-降序）")
    private String order = "desc";

    @Schema(description = "当前页", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页数量", example = "10")
    private Integer pageSize = 10;
}
