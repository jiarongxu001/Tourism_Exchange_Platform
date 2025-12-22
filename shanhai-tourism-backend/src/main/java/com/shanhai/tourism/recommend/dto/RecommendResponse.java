package com.shanhai.tourism.recommend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 推荐响应DTO
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@Schema(description = "推荐响应")
public class RecommendResponse {

    @Schema(description = "景点ID")
    private Long id;

    @Schema(description = "景点名称")
    private String name;

    @Schema(description = "景点描述")
    private String description;

    @Schema(description = "景点分类")
    private String category;

    @Schema(description = "景点等级")
    private String level;

    @Schema(description = "景点图片")
    private String images;

    @Schema(description = "景点位置")
    private String location;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "价格")
    private BigDecimal price;

    @Schema(description = "评分")
    private BigDecimal rating;

    @Schema(description = "浏览数")
    private Integer viewCount;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "推荐分数")
    private BigDecimal recommendScore;

    @Schema(description = "推荐理由")
    private String reason;
}
