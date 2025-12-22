package com.shanhai.tourism.attraction.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 景点响应DTO
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@Schema(description = "景点响应")
public class AttractionResponse {

    @Schema(description = "景点ID")
    private Long id;

    @Schema(description = "景点名称")
    private String name;

    @Schema(description = "景点描述")
    private String description;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区县")
    private String district;

    @Schema(description = "详细地址")
    private String address;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "景点分类")
    private String category;

    @Schema(description = "景点等级")
    private String level;

    @Schema(description = "门票价格")
    private BigDecimal ticketPrice;

    @Schema(description = "开放时间")
    private String openingHours;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "景点图片")
    private String images;

    @Schema(description = "标签")
    private String tags;

    @Schema(description = "浏览次数")
    private Integer viewCount;

    @Schema(description = "点赞次数")
    private Integer likeCount;

    @Schema(description = "收藏次数")
    private Integer collectionCount;

    @Schema(description = "评论次数")
    private Integer commentCount;

    @Schema(description = "评分")
    private BigDecimal rating;

    @Schema(description = "景区负责人ID")
    private Long managerId;

    @Schema(description = "景区负责人名称")
    private String managerName;

    @Schema(description = "状态：0-下架，1-上架，2-待审核")
    private Integer status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;
}
