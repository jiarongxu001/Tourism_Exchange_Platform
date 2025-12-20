package com.shanhai.tourism.attraction.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 景点查询请求DTO
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@Schema(description = "景点查询请求")
public class AttractionQueryRequest {

    @Schema(description = "关键词（景点名称）")
    private String keyword;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "景点分类")
    private String category;

    @Schema(description = "景点等级")
    private String level;

    @Schema(description = "标签")
    private String tag;

    @Schema(description = "状态：0-下架，1-上架，2-待审核")
    private Integer status;

    @Schema(description = "排序字段（viewCount-浏览量，rating-评分，createTime-创建时间）")
    private String orderBy = "createTime";

    @Schema(description = "排序方式（asc-升序，desc-降序）")
    private String order = "desc";

    @Schema(description = "当前页", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页数量", example = "10")
    private Integer pageSize = 10;
}
